import os
import psycopg2
from psycopg2 import sql

# Database connection details for Docker environment
DB_CONFIG = {
    "dbname": "bunker_db",
    "user": "root",
    "password": "root",
    "host": "postgres_db",
    "port": 5432
}

from pathlib import Path


def resolve_data_dir() -> str:
    raw_lang = os.getenv("GAME_LANGUAGE", "en").strip().lower()
    lang = raw_lang if raw_lang in {"ru", "en"} else "en"
    print(f"{raw_lang}")
    print(f"\n{lang}")
    candidates = [
        f"scripts/data-{lang}",
        f"data-{lang}",
    ]
    for candidate in candidates:
        if Path(candidate).exists():
            return candidate

    return f"scripts/data-{lang}"

def seed_database():
    data_dir = resolve_data_dir()
    
    if not os.path.exists(data_dir):
        print(f"Error: The directory '{data_dir}' does not exist.")
        return

    conn = None
    cursor = None
    try:
        print("Connecting to the database...")
        conn = psycopg2.connect(**DB_CONFIG)
        cursor = conn.cursor()
        print("Connected successfully!\n")

        txt_files = [f for f in os.listdir(data_dir) if f.endswith(".txt")]

        if not txt_files:
            print("No .txt files found in the 'data' directory.")
            return

        print(f"Found {len(txt_files)} text file(s) to process.\n")

        for filename in txt_files:
            table_name = os.path.splitext(filename)[0].lower().strip()
            file_path = os.path.join(data_dir, filename)

            print(f"Processing '{filename}' -> Table: [{table_name}]")

            create_table_query = sql.SQL("""
                CREATE TABLE IF NOT EXISTS {} (
                    id SERIAL PRIMARY KEY,
                    value TEXT
                );
            """).format(sql.Identifier(table_name))
            
            cursor.execute(create_table_query)

            inserted_count = 0
            with open(file_path, "r", encoding="utf-8") as file:
                for line in file:
                    item = line.strip()
                    
                    if not item or item.startswith("#"):
                        continue

                    insert_query = sql.SQL("""
                        INSERT INTO {} (value) 
                        VALUES (%s);
                    """).format(sql.Identifier(table_name))
                    
                    cursor.execute(insert_query, (item,))
                    inserted_count += 1

            print(f"   ✔ Inserted {inserted_count} rows into table '{table_name}'.")

        conn.commit()
        print("\nAll files have been successfully seeded into their respective tables!")

    except Exception as e:
        print(f"\nAn error occurred: {e}")
        if conn:
            conn.rollback()
            print("Transaction rolled back.")
            
    finally:
        if cursor:
            cursor.close()
        if conn:
            conn.close()
            print("Database connection closed.")

if __name__ == "__main__":
    seed_database()