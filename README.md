# Project 1-2

---

## 1. ODE Solver Application

The entry point is the `Main.java` file located in the `odegui` package.

When you run this, it opens a multi-window graphical user interface (GUI) designed to let the user input, solve, and visualize systems of ordinary differential equations (ODEs).

The GUI consists of several distinct windows or panels:

### a) Graph Window

- Displays line graphs where the X-axis corresponds to time (`t`), and the Y-axis corresponds to the values of the variables being solved.
- The graph can display multiple variables simultaneously.
- If the user chooses to run more than one numerical solver, the graph will show the results from each solver for a single selected variable, allowing direct comparison of solver accuracy and performance.

### b) Equations Window

- The user inputs the ODEs here, one per line.
- To add additional equations, there is an **Add equation** button.
- After inputting all the equations, the user presses the **Load** button.
- If the equations are syntactically correct and no errors are found, the **Load** button changes to **Loaded**.
- If errors are detected, an error message window pops up detailing the issue.
- The equations must be input in the specific format of derivatives, e.g. `y' = -2 * y` where `y'` denotes the derivative of `y` with respect to time.

### c) Parameters Window

- Once equations are successfully loaded, this window allows the user to input numerical values for any parameters (constants) that appear in the equations but are not variables themselves.
- These parameters affect the dynamics and are treated as fixed numerical constants during simulation.

### d) Initial Values Window

- Also available after loading the equations.
- The user inputs the initial values for each variable at the start time (initial conditions).
- These initial values serve as the starting point for the numerical integration.

### e) Solvers Window

- Lets the user select which numerical solvers to use for solving the system of ODEs.
- Multiple solvers can be selected simultaneously, which is useful for accuracy comparison.
- After selecting multiple solvers and loading the equations, the user can also select the variable whose results will be displayed in the graph for comparison.
- The user can assign different colors to the output curves of each solver to distinguish them visually on the graph.

### f) Options Window

- Contains input fields to specify the start time, end time, and time step (Δt) for the simulation.
- Pressing the **Update** button runs the solvers over the specified time range with the given step size.
- After the simulation finishes, the output window updates with the final values of each variable at the end time, and the graph updates to show the full time evolution of the variables.

### g) Graph Settings Window

- Allows toggling the visibility of each variable's curve on the graph by clicking an "eye" button.
- Users can also change the color of the curve corresponding to each variable for better visualization.

### h) Output Window

- Shows textual output after the simulation finishes.
- Displays the name of each solver followed by the computed variable values at the final time point.
- Values are comma-separated for clarity.

---

## 2. Output File Generation

- Once the user runs the ODE solver via the Equations window, the application creates a file named `rk4_output.csv`.
- Once the user runs the ODE solver with the gradient descent via the Spacecraft window, the application creates a file named `rk4_outputFinal.csv`.
- This CSV file contains the time series data of the variables computed by the Runge-Kutta 4 (RK4) solver.
- The file format is suitable for post-processing or visualization by other modules.

---

## 3. Solar System Visualization

- After generating the `rk4_output.csv` file, the user can run the `VisualizationApp` class.
- This class launches the solar system simulation visualization.
- It includes interactive controls for:
    - Camera movement (e.g. zoom, pan)
    - input z for zoom in and s for zoom out.
    - input a to go up and e to go down.
    - input q to go left and d to go right.
    - Adjusting simulation speed (time acceleration or slowing)
    - Changing the scale of planets for visualization clarity.
- The solar system simulation uses the physics calculations derived from the ODE solutions, enabling visual representation of planetary orbits and spacecraft movement.

---

## 4. Physics Package

- All core physics computations, such as gravitational forces, orbital dynamics, and spacecraft motion, are encapsulated in classes within the `physics` package.
- This package is responsible for numerically solving the equations of motion and implementing physical laws.
- It serves as the computational backend for both the ODE solver and the visualization.

---

## 5. Probe Controllers

- The project contains two different probe controllers.
- Each controller class runs independently and simulates the motion and control of a probe.
- Both controllers employ the `LandingModule` class.
- The `LandingModule` handles the probe’s landing dynamics — managing thrusters, orientation, and movement to ensure controlled descent and landing on a planetary surface.

---

## 6. Wind Simulation System

- Wind simulation is designed to add environmental complexity to the probe’s landing scenario.
- Several classes collaborate to model different aspects of wind.
- The class responsible for outputting actual wind velocity values (that affect the probe during simulation) is the `Wind` class.
- Other classes provide inputs, but `Wind` returns the combined and processed wind vectors at given positions and times.
