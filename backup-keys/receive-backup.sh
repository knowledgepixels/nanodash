#!/bin/sh

# Stores one backup archive, read from standard input, on a target server.
#
# It is meant as the forced command of the SSH key that a source server sends its backups
# with, so that this key can do nothing on the target but add a backup (see notes.md):
#
#   restrict,command="/usr/local/bin/nanodash-receive-backup <source server name>" ssh-rsa AAAA...
#
# The source server is named by that line and not by the sender, and so is the file. Of the
# command the sender asks for, only the checksum of the archive is read, and the rest is
# ignored. Nothing is read back, listed, replaced or deleted, apart from what an interrupted
# transfer of the same source left unfinished.

set -eu

SOURCE_NAME="${1:-}"
BACKUP_ROOT="/var/backup"
# Many times the size of an archive of user keys; keeps a sender from filling the disk
# with one transfer.
MAX_BYTES=268435456

case "$SOURCE_NAME" in
    ""|.*|*[!A-Za-z0-9._-]*)
        echo "receive-backup: no valid source server name given" >&2
        exit 2
        ;;
esac

# backup.sh starts its command with ": sha256=<checksum>;". Without it nothing is kept: a
# connection that breaks half way looks like the end of the archive.
EXPECTED=$(printf '%s\n' "${SSH_ORIGINAL_COMMAND:-}" | sed -n 's/^: sha256=\([0-9a-f]\{64\}\);.*$/\1/p' | head -n 1)
if [ -z "$EXPECTED" ]; then
    echo "receive-backup: the sender gave no checksum of the archive" >&2
    exit 6
fi

umask 077
TARGET_DIR="${BACKUP_ROOT}/${SOURCE_NAME}"
mkdir -p "$TARGET_DIR"

# What a transfer left behind that was cut off too hard to tidy up after itself.
find "$TARGET_DIR" -maxdepth 1 -type f -name '.incoming.*' -mmin +60 -exec rm -f {} + 2>/dev/null || true

INCOMING=$(mktemp "${TARGET_DIR}/.incoming.XXXXXX")
# Also when the connection is lost half way: the shell does not run the EXIT trap for
# a signal it has no trap for.
trap 'rm -f "$INCOMING"' EXIT
trap 'exit 1' HUP INT TERM PIPE

head -c "$((MAX_BYTES + 1))" > "$INCOMING"
SIZE=$(wc -c < "$INCOMING" | tr -d ' ')

if [ "$SIZE" -eq 0 ]; then
    echo "receive-backup: nothing received" >&2
    exit 3
fi
if [ "$SIZE" -gt "$MAX_BYTES" ]; then
    echo "receive-backup: more than ${MAX_BYTES} bytes received" >&2
    exit 3
fi

if [ "$(sha256sum "$INCOMING" | cut -d' ' -f1)" != "$EXPECTED" ]; then
    echo "receive-backup: the archive did not arrive complete" >&2
    exit 6
fi

# Only what backup.sh produces is kept: an age file, or one that openssl encrypted with a
# password. An archive that was not encrypted is refused.
if [ "$(head -c 21 "$INCOMING" | tr -d '\000')" = "age-encryption.org/v1" ]; then
    EXTENSION="age"
elif [ "$(head -c 8 "$INCOMING" | tr -d '\000')" = "Salted__" ]; then
    EXTENSION="enc"
else
    echo "receive-backup: this is not an encrypted backup" >&2
    exit 4
fi

NAME="keys_backup_${SOURCE_NAME}_$(date -u +%Y-%m-%dT%H:%M:%S+00:00).tar.gz.${EXTENSION}"

# ln fails if the name is taken, so an earlier backup is never replaced.
if ! ln "$INCOMING" "${TARGET_DIR}/${NAME}" 2>/dev/null; then
    echo "receive-backup: ${NAME} exists already" >&2
    exit 5
fi

echo "receive-backup: stored ${NAME} (${SIZE} bytes)"
