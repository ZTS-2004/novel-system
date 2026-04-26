import subprocess
import sys

# Generate bcrypt hash for admin123 using Python bcrypt
result = subprocess.run([
    sys.executable, '-c',
    'import bcrypt; print(bcrypt.hashpw(b"admin123", bcrypt.gensalt(rounds=10)).decode())'
], capture_output=True, text=True)

if result.returncode != 0:
    print(f"Error generating hash: {result.stderr}")
    sys.exit(1)

password_hash = result.stdout.strip()
print(f"Generated hash for admin123: {password_hash}")

# Write SQL file
sql_content = f"UPDATE user SET username='admin', password='{password_hash}' WHERE id=1;"
with open('d:\\code\\novel-system\\backend\\update_admin.sql', 'w') as f:
    f.write(sql_content)

print(f"SQL written to update_admin.sql")

# Execute SQL via stdin
mysql_cmd = ['mysql', '-uroot', '-p123456', 'novel_system']
sql_proc = subprocess.Popen(mysql_cmd, stdin=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
stdout, stderr = sql_proc.communicate(input=sql_content + '\n')

if sql_proc.returncode == 0:
    print("Database updated successfully!")
    # Verify
    verify_proc = subprocess.run(['mysql', '-uroot', '-p123456', 'novel_system', '-e', "SELECT id, username FROM user WHERE id=1;"], capture_output=True, text=True)
    print(verify_proc.stdout)
else:
    print(f"MySQL error: {stderr}")