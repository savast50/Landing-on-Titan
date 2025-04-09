# Project 1-2

## ODE solver App instructions

Run the `Main.java` file in the `odegui` package. The program consists of separate windows:

- Graph

Contains the line graph. X-axis is time, y-axis is the value of the variables. Multiple variables can be plotted. If more than one solver is chosen, the graph will display the results of each solver for one chosen variable.

- Equations

Here the user can input equations. To add more equations, press `Add equation`. When the equations have been added, press `Load`. If no errors will be found, the button will turn into `Loaded`. Otherwise, an error screen will pop up.
> The equations have to be in this format: `y' = -2 * y`.

- Parameters

After the equations have been loaded, the user can input values for the parameters, which are values in the equations that are not variables (meaning they act like constants).

- Initial values

After the equations have been loaded, the user can input values for the initial values.

- Solvers

Here the user can select the solver to be used for calculation. The user may also add more solvers, which can be useful for comparing their accuracy. If the equations have been loaded and more than one solver has been selected, the user will also be able to select a variable that will be displayed in the graph. A color can be selected for each solver, which corresponds to the color of the curve of the solver's solution.

- Options

This window contains three input fields for the starting time, end time and the time step. It also contains the button `Update`, which solves the equations, prints the output in the
output window and updates the graph.

- Graph settings

Here the user can toggle the visibility of a variable in the graph by pressing the "👁" button. The user may also change the color of the curve of the corresponding variable in the graph.

- Output

After pressing `Update` in the Options panel, this window will show the result: the solver's name and then all of the values for the corresponding variables, separated by commas. The result will be the values when t equals the end time. 