Idea of backing up user keys:
Periodically, twice a day, by a cron task, a script will encrypt all the keys from  ~/.nanopub/nanodash-users/
into one backup file and send it over ssh to one or more other servers.

The backup file is encrypted in one of two ways:
- To the public keys of the people who may open a backup (`BACKUP_AGE_RECIPIENT`, with [age](https://age-encryption.org/)). Their private keys are not needed for making backups and stay off the servers, so that a server holds nothing that opens the backups it has sent. This is the recommended way.
- With a password (`BACKUP_ENCRYPTION_PASSWORD`), which the server that makes the backups then has to hold. The password must be defined by the administrator and stored on a secure place.

Set-Up:
On the source and the target server, the admin initially must create the user named "backup_user" which is used for the ssh connection. The public key of the source-server's "backup_user" user must be added to the authorized_keys in the target server. The private key of this user is mounted into the container of the source server to be used for the ssh connection.

Source server:
`sudo adduser backup_user`
`sudo -H -u backup_user bash`
`ssh-keygen -t rsa -b 4096 -C "backup_user@<server>"`

Still as backup_user, write down the host key of each target server, so that a backup only goes to a server that has this key. Each line is the name of the target server as it is given in TARGET_SERVERS, followed by the content of `/etc/ssh/ssh_host_ed25519_key.pub` as read on that target server (and not as it is offered over the network, which is what is to be checked):
`vim ~/.ssh/known_hosts`
`exit`
This file is mounted into the container too. Without it the script warns on every run and sends the backups to whatever server answers. A target server that is set up anew gets a new host key, and no backups until its line is replaced.

Target server:
`sudo adduser backup_user`
`sudo -H -u backup_user bash`
`mkdir ~/.ssh`
`vim ~/.ssh/authorized_keys`
Add the public key of the source server's "backup_user" user to the authorized_keys file.
`exit`
Create a directory for the backup files:
`sudo mkdir /var/backup`
`sudo chown backup_user /var/backup`

Recommended on the target server: let the key of the source server do nothing but add a backup. Install the receiving script:
`sudo install -m 755 receive-backup.sh /usr/local/bin/nanodash-receive-backup`
and put this in front of the source server's key in the authorized_keys file, on the same line, with the source server's SOURCE_SERVER_NAME:
`restrict,command="/usr/local/bin/nanodash-receive-backup <source server name>" ssh-rsa AAAA...`
With this, the key gets no shell, no file transfer and no forwarding: whatever it asks for, the target server stores what it sends as a new file in `/var/backup/<source server name>/`, under a name the target server chooses, and only if it is an encrypted backup that arrived complete. It cannot read, list, replace or delete the backups that are there. Without this line the key can do on the target server whatever "backup_user" can.

Starting docker container for source server:
`cp docker-compose.override.yml.template docker-compose.override.yml`

Fill in the Env-Variables in `docker-compose.override.yml`:
- BACKUP_AGE_RECIPIENT: The age public keys (`age1...`) the backup file is encrypted to. Separated by space. Make a key pair with `age-keygen -o key.txt` on your own machine, not on a server; the public key is printed and is also in the file. Keep the file on a secure place: without it the backups cannot be opened.
- BACKUP_ENCRYPTION_PASSWORD: The password used for encrypting the backup file, if BACKUP_AGE_RECIPIENT is not set. Ensure to save it on a secure place.
- TARGET_SERVERS: The target servers where the backup file will be stored. Separated by space.
- TARGET_USER: The user on the target server who will receive the backup file.
- SOURCE_SERVER_NAME: The name of the source server, used for naming the backup file. Letters, digits, `.`, `_` and `-` only.

Get the images and start the containers (source server):
`docker compose pull`
`docker compose down && docker compose up -d`

To make a backup right away, and see that it arrives:
`docker compose exec backup-keys /usr/local/bin/backup.sh`
The script goes on with the other target servers if one of them fails, names the ones that failed, and then ends with an error. The output of the runs by cron is in `/var/log/cron.log` in the container.

For decryption of the backup file:
- A file ending in `.age`, on the machine that has the private key:
`age -d -i key.txt <backup-file.tar.gz.age> | tar -xzf -`
- A file ending in `.enc`:
`openssl enc -d -aes-256-cbc -pbkdf2 -in <backup-file.tar.gz.enc> -out backup.tar.gz -k <password>`

Building and pushing the docker image for backup-keys:
`cd <.../nanodash/backup-keys>` 
`docker build -t nanopub/nanodash-backup-keys:latest .`
`docker push nanopub/nanodash-backup-keys:latest`
