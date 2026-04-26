import subprocess
import sys

result = subprocess.run([
    sys.executable, '-c',
    'import bcrypt; print(bcrypt.hashpw(b"admin123", bcrypt.gensalt(rounds=10)).decode())'
], capture_output=True, text=True)

if result.returncode == 0:
    password_hash = result.stdout.strip()
    print(f"Generated hash: {password_hash}")

    # Update database
    update_sql = f"UPDATE user SET password = '{password_hash}' WHERE username = 'admin';"
    print(f"SQL: {update_sql}")

    mysql_cmd = f'mysql -uroot -p123456 novel_system -e "{update_sql}"'
    mysql_result = subprocess.run(mysql_cmd, shell=True, capture_output=True, text=True)
    if mysql_result.returncode == 0:
        print("Database updated successfully!")
    else:
        print(f"MySQL error: {mysql_result.stderr}")
else:
    print(f"Python error: {result.stderr}")