import mysql.connector

conn = mysql.connector.connect(
    host='localhost',
    user='root',
    password='123456',
    database='novel_system'
)

cursor = conn.cursor()
hash_val = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi'

cursor.execute("UPDATE user SET password = %s WHERE username = %s", (hash_val, '管理员001'))
conn.commit()
print(f"Updated {cursor.rowcount} rows")

cursor.execute("SELECT username, SUBSTRING(password, 1, 15) FROM user WHERE username = '管理员001'")
print(cursor.fetchone())

cursor.close()
conn.close()
