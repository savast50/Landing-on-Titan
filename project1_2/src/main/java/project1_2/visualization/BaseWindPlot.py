import numpy as np
import matplotlib.pyplot as plt
import pandas as pd
import os

print(f"Current working directory: {os.getcwd()}")

# Define the path to the CSV file
# Using a relative path for collaboration, based on the reported working directory
CSV_FILE_PATH = 'project1_2/src/main/java/project1_2/Physics/BaseWindFunction.csv'

# Check if the CSV file exists
if not os.path.exists(CSV_FILE_PATH):
    print(f"Error: CSV file not found at {CSV_FILE_PATH}")
    print("Please run the Java code (e.g., BaseWindSpline.main()) to generate the CSV file first.")
    exit()

# Read data from the CSV file using pandas
try:
    df = pd.read_csv(CSV_FILE_PATH)
except Exception as e:
    print(f"Error reading CSV file: {e}")
    exit()

# Corrected column names based on CSVwriter.java logic
# The x-coordinates of the spline are under 'Time'
# The y-coordinates of the spline are under 'BaseWindSpline_x' (as it's the first field from the 'names' loop)
x_values = df['Time']
y_values = df['BaseWindSpline_x']


# Plot the points and connect them with straight lines
plt.figure(figsize=(10, 6))
plt.plot(x_values, y_values, linestyle='-', label='Spline Evaluation Points') # Removed markers for smoother line


plt.xlabel('x in km')
plt.ylabel('f(x) in m/s')
plt.title('Wind Base Speed (No Gusts)')
plt.grid(True)
plt.legend()
plt.show()