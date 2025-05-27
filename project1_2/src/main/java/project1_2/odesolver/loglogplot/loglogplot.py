import pandas as pd
import matplotlib.pyplot as plt
import numpy as np

df = pd.read_csv('loglog.csv')
h_values = df.columns[1:].astype(float)

plt.figure()

# Plot the solver errors
for index, row in df.iterrows():
    solver = row[0]
    errors = row[1:].astype(float)
    plt.plot(h_values, errors, label=solver)

# Reference lines for convergence rates
# Pick a reference point - adjust these values based on your data range
h_ref = 1e-3
error_ref = 1e-6

# Theoretical convergence lines: Error = C * h^p
slope_1 = error_ref * (h_values / h_ref)**1  # O(h^1) - Euler
slope_2 = error_ref * (h_values / h_ref)**2  # O(h^2) - Heun  
slope_4 = error_ref * (h_values / h_ref)**4  # O(h^4) - RK4

plt.loglog(h_values, slope_1, 'k--', alpha=0.7, label='O(h¹) slope')
plt.loglog(h_values, slope_2, 'gray', linestyle='--', alpha=0.7, label='O(h²) slope')
plt.loglog(h_values, slope_4, 'lightgray', linestyle='--', alpha=0.7, label='O(h⁴) slope')

plt.xlabel('Step size h (log scale)')
plt.ylabel('Error (log scale)')
plt.title('Log-Log Error Plot by Solver')
plt.grid(True, which="both", ls="--")
plt.legend()
plt.show()
