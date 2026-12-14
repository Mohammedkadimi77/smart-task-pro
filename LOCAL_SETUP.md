# Local configuration

Export MYSQL_PASSWORD and MYSQL_ROOT_PASSWORD for Compose. Set MYSQL_PASSWORD and a fresh JWT_SECRET (at least 64 random bytes encoded as hex) in the backend environment. Rotate existing MySQL accounts separately. Changing Compose variables does not update an existing volume.
