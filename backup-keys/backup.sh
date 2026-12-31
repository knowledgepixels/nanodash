#!/bin/sh

# Fail on error
set -e

# Configuration
SOURCE_DIR="${HOME}/.nanopub/nanodash-users"
TMP_BACKUP_DIR="/tmp/backup_stage"
TIMESTAMP=$(date -Iseconds)
# Ensure SOURCE_SERVER_NAME is set, default to hostname if not
SERVER_NAME="${SOURCE_SERVER_NAME:-$(hostname)}"
ARCHIVE_NAME="keys_backup_${SERVER_NAME}_${TIMESTAMP}.tar.gz"
SSH_KEY="${BACKUP_SSH_KEY:-/root/backup_user/.ssh/id_rsa}"
KNOWN_HOSTS="${BACKUP_KNOWN_HOSTS:-/root/backup_user/.ssh/known_hosts}"

# Check for required environment variables
if [ -z "$BACKUP_AGE_RECIPIENT" ] && [ -z "$BACKUP_ENCRYPTION_PASSWORD" ]; then
    echo "Error: neither BACKUP_AGE_RECIPIENT nor BACKUP_ENCRYPTION_PASSWORD is set."
    exit 1
fi

if [ -z "$TARGET_SERVERS" ] || [ -z "$TARGET_USER" ]; then
    echo "Error: TARGET_SERVERS and TARGET_USER environment variables must be set."
    exit 1
fi

# The server name becomes part of a path on the target servers.
case "$SERVER_NAME" in
    ""|.*|*[!A-Za-z0-9._-]*)
        echo "Error: the server name '$SERVER_NAME' may only have letters, digits, '.', '_' and '-'."
        exit 1
        ;;
esac

# Create staging directory, and empty it again however this script ends. It used to be
# emptied only after a successful transfer, so every failed one left its files behind.
cleanup() {
    rm -rf "$TMP_BACKUP_DIR"
}
trap cleanup EXIT
cleanup
mkdir -p "$TMP_BACKUP_DIR"
chmod 700 "$TMP_BACKUP_DIR"

echo "Starting backup at $(date)..."

if [ ! -d "$SOURCE_DIR" ]; then
    echo "Error: Source directory $SOURCE_DIR does not exist."
    exit 1
fi

# 1. Archive and 2. Encrypt
# In one step, so that the archive of all private keys is never written to disk unencrypted.
# Without pipefail a failing tar would go unnoticed and leave a truncated backup.
set -o pipefail
if [ -n "$BACKUP_AGE_RECIPIENT" ]; then
    # To the public keys of the people who may open a backup (see notes.md). This server
    # then holds nothing that opens the backups it has sent.
    ENCRYPTED_NAME="${ARCHIVE_NAME}.age"
    RECIPIENT_ARGS=""
    for RECIPIENT in $BACKUP_AGE_RECIPIENT; do
        RECIPIENT_ARGS="$RECIPIENT_ARGS -r $RECIPIENT"
    done
    echo "Archiving keys from $SOURCE_DIR and encrypting them to the recipients..."
    # shellcheck disable=SC2086
    tar -czf - -C "$(dirname "$SOURCE_DIR")" "$(basename "$SOURCE_DIR")" \
        | age $RECIPIENT_ARGS -o "${TMP_BACKUP_DIR}/${ENCRYPTED_NAME}"
else
    # With a password, using openssl aes-256-cbc.
    # -pbkdf2 is recommended for newer openssl versions to derive key from password.
    ENCRYPTED_NAME="${ARCHIVE_NAME}.enc"
    echo "Archiving keys from $SOURCE_DIR and encrypting them with the password..."
    tar -czf - -C "$(dirname "$SOURCE_DIR")" "$(basename "$SOURCE_DIR")" \
        | openssl enc -aes-256-cbc -pbkdf2 -salt -out "${TMP_BACKUP_DIR}/${ENCRYPTED_NAME}" -pass env:BACKUP_ENCRYPTION_PASSWORD
fi

# 3. Transfer
# Only to servers whose host keys are in the known hosts file, if there is one: a server
# that merely answers at a target's address gets nothing.
if [ -s "$KNOWN_HOSTS" ]; then
    HOST_KEY_OPTS="-o StrictHostKeyChecking=yes -o UserKnownHostsFile=$KNOWN_HOSTS -o GlobalKnownHostsFile=/dev/null"
else
    echo "Warning: no known hosts file at $KNOWN_HOSTS, so the target servers are not verified (see notes.md)."
    HOST_KEY_OPTS="-o StrictHostKeyChecking=no"
fi

TARGET_DIR="/var/backup/${SERVER_NAME}"
TARGET_FILE="${TARGET_DIR}/${ENCRYPTED_NAME}"
# Sent along, so that a target keeps the archive only if all of it arrived: a connection
# that breaks half way otherwise looks like the end of the archive.
CHECKSUM=$(sha256sum "${TMP_BACKUP_DIR}/${ENCRYPTED_NAME}" | cut -d' ' -f1)
FAILED=""

for TARGET_SERVER in $TARGET_SERVERS; do
    echo "Transferring backup to ${TARGET_USER}@${TARGET_SERVER}..."
    # The archive goes over standard input. A target that restricts this key to receiving
    # backups (receive-backup.sh) takes only the checksum from the command below, and
    # stores the archive under a name of its own; any other target runs the command. A
    # target that fails does not keep the others from getting their copy.
    # shellcheck disable=SC2086,SC2029
    if ssh -T $HOST_KEY_OPTS -o BatchMode=yes -o ConnectTimeout=30 -i "$SSH_KEY" \
            "${TARGET_USER}@${TARGET_SERVER}" \
            ": sha256=${CHECKSUM}; umask 077; mkdir -p '${TARGET_DIR}' && cat > '${TARGET_FILE}.part' && echo '${CHECKSUM}  ${TARGET_FILE}.part' | sha256sum -c - > /dev/null && mv '${TARGET_FILE}.part' '${TARGET_FILE}' || { rm -f '${TARGET_FILE}.part'; exit 1; }" \
            < "${TMP_BACKUP_DIR}/${ENCRYPTED_NAME}"; then
        echo "Stored on ${TARGET_SERVER}."
    else
        echo "Error: transfer to ${TARGET_SERVER} failed."
        FAILED="${FAILED} ${TARGET_SERVER}"
    fi
done

# 4. Cleanup: done by the trap above.

if [ -n "$FAILED" ]; then
    echo "Backup completed with errors at $(date): not stored on${FAILED}."
    exit 1
fi

echo "Backup completed successfully at $(date)."
