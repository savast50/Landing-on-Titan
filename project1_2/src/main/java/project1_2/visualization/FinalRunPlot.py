import numpy as np
import matplotlib.pyplot as plt
import pandas as pd
import os

print(f"Current working directory: {os.getcwd()}")

# Define the path to the CSV file
# Using a relative path for collaboration, based on the expected working directory
CSV_FILE_PATH = 'project1_2/src/main/java/project1_2/Physics/FinalWindRun.csv'

# Check if the CSV file exists
if not os.path.exists(CSV_FILE_PATH):
    print(f"Error: CSV file not found at {CSV_FILE_PATH}")
    print("Please run the Java Wind.main() to generate the CSV file first.")
    exit()

# Read data from the CSV file using pandas
try:
    df = pd.read_csv(CSV_FILE_PATH)
except Exception as e:
    print(f"Error reading CSV file: {e}")
    exit()

# Assuming the CSV has columns named 'Time' (for altitude) and 'FinalWindRun_x' (for wind values)
x_values = df['Time'] # This will be altitude
y_values = df['FinalWindRun_x'] # This will be wind speed


# Plot the points and connect them with straight lines
plt.figure(figsize=(10, 6))
plt.plot(x_values, y_values, linestyle='-', label='Total Wind Speed') 


plt.xlabel('Altitude in km')
plt.ylabel('Wind Speed in m/s')
plt.title('Simulated Wind During Descent')
plt.grid(True)
plt.legend()
plt.show()