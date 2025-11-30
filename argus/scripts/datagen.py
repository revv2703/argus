import uuid
import random
import time
import psycopg2


DB_CONFIG = {
    "dbname": "fraud_db",
    "user": "postgres",
    "password": "postgres",
    "host": "localhost",
    "port": "5432"
}

USERS = [
    {"name": "Alice (Normal)",   "id": "11111111-1111-1111-1111-111111111111"},
    {"name": "Bob (Wealthy)",    "id": "22222222-2222-2222-2222-222222222222"},
    {"name": "Eve (Fraudster)",  "id": "33333333-3333-3333-3333-333333333333"}
]

MERCHANTS = ["Amazon", "Apple", "Uber", "Starbucks", "Walmart", "Target"]
LOCATIONS = ["NY", "CA", "TX", "WA", "IL"]

def get_connection():
    return psycopg2.connect(**DB_CONFIG)

def generate_transaction(conn):
    cursor = conn.cursor()


    user = random.choice(USERS)


    if user["name"] == "Alice (Normal)":
        amount = round(random.uniform(10.0, 100.0), 2)
    elif user["name"] == "Bob (Wealthy)":
        amount = round(random.uniform(100.0, 2000.0), 2)
    elif user["name"] == "Eve (Fraudster)":

        if random.random() > 0.8:
            amount = round(random.uniform(5001.0, 9000.0), 2)
        else:
            amount = round(random.uniform(5.0, 50.0), 2)

    merchant = random.choice(MERCHANTS)
    location = random.choice(LOCATIONS)

    sql = """
        INSERT INTO transactions (user_id, amount, merchant, location, ts)
        VALUES (%s, %s, %s, %s, %s)
    """

    print(f"Sending: {user['name']} | ${amount} | {merchant} | {location} | {time.strftime('%Y-%m-%d %H:%M:%S')}")
    cursor.execute(sql, (user['id'], amount, merchant, location, time.strftime('%Y-%m-%d %H:%M:%S')))
    conn.commit()
    cursor.close()

if __name__ == "__main__":
    conn = get_connection()
    try:
        print(">>> Starting Traffic Simulator (Press Ctrl+C to stop)")
        while True:
            generate_transaction(conn)
            time.sleep(random.uniform(0.5, 2.0))
    except KeyboardInterrupt:
        print("\nStopping...")
    finally:
        conn.close()