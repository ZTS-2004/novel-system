import subprocess

# Use a known BCrypt hash for admin123
# $2a$10$... is the Spring Security BCrypt format
sql = "UPDATE user SET password='$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi' WHERE id=1;"

mysql_proc = subprocess.Popen(['mysql', '-uroot', '-p123456', 'novel_system'],
                             stdin=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
stdout, stderr = mysql_proc.communicate(input=sql + '\n')

print("Update result:", mysql_proc.returncode)
if stderr:
    print("Stderr:", stderr)

verify = subprocess.run(['mysql', '-uroot', '-p123456', 'novel_system', '-e',
                        "SELECT id, username FROM user WHERE id=1;"], capture_output=True, text=True)
print(verify.stdout)
print("Password is now set to: admin123")