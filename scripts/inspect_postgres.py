import psycopg2

conn = psycopg2.connect(
    host="localhost",
    port=5434,
    dbname="npte",
    user="postgres",
    password="postgres"
)

cur = conn.cursor()
cur.execute("SELECT * FROM topics;")
rows = cur.fetchall()

for row in rows:
    print(row)

cur.close()
conn.close()