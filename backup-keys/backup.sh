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
ENCRYPTED_NAME="${ARCHIVE_NAME}.enc"

# Check for required environment variables
if [ -z "$BACKUP_ENCRYPTION_PASSWORD" ]; then
    echo "Error: BACKUP_ENCRYPTION_PASSWORD environment variable is not set."
    exit 1
fi

if [ -z "$TARGET_SERVERS" ] || [ -z "$TARGET_USER" ]; then
    echo "Error: TARGET_SERVERS and TARGET_USER environment variables must be set."
    exit 1
fi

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
# The result is the same file as before, and is decrypted the same way (see notes.md).
# Using openssl aes-256-cbc.
# -pbkdf2 is recommended for newer openssl versions to derive key from password.
echo "Archiving and encrypting keys from $SOURCE_DIR..."
# Without pipefail a failing tar would go unnoticed and leave a truncated backup.
set -o pipefail
tar -czf - -C "$(dirname "$SOURCE_DIR")" "$(basename "$SOURCE_DIR")" \
    | openssl enc -aes-256-cbc -pbkdf2 -salt -out "${TMP_BACKUP_DIR}/${ENCRYPTED_NAME}" -pass env:BACKUP_ENCRYPTION_PASSWORD

# 3. Transfer
# Ensure target directory hierarchy exists (requires ssh access to execute commands, or assumes it exists)
TARGET_PATH="/var/backup/${SERVER_NAME}/${ENCRYPTED_NAME}"

for TARGET_SERVER in $TARGET_SERVERS; do
    echo "Transferring backup to ${TARGET_USER}@${TARGET_SERVER}..."
    # We attempt to create the directory first. This might fail if the user doesn't have permissions to run mkdir,
    # but usually backup users are set up to allow this or the dir is pre-created.
    ssh -o StrictHostKeyChecking=no -i /root/backup_user/.ssh/id_rsa "${TARGET_USER}@${TARGET_SERVER}" "mkdir -p /var/backup/${SERVER_NAME}" || echo "Warning: Could not create remote directory, assuming it exists or SCP will handle it..."

    scp -o StrictHostKeyChecking=no -i /root/backup_user/.ssh/id_rsa "${TMP_BACKUP_DIR}/${ENCRYPTED_NAME}" "${TARGET_USER}@${TARGET_SERVER}:${TARGET_PATH}"
done

# 4. Cleanup: done by the trap above.

echo "Backup completed successfully at $(date)."
