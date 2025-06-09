package project1_2.odegui;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.NumberFormatter;

import project1_2.odegui.LineGraph.LineGraphMode;
import project1_2.odesolver.EulerSolver;
import project1_2.odesolver.HeunSolver;
import project1_2.odesolver.LogLogPlot;
import project1_2.odesolver.LogLogPlot.LogLogOutput;
import project1_2.odesolver.ODEParser;
import project1_2.odesolver.ODEParser.ParseError;
import project1_2.odesolver.ODESystem.Function;
import project1_2.odesolver.ODESolver;
import project1_2.odesolver.ODESystem;
import project1_2.odesolver.RK4Solver;

import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;

public class
App {
    JFrame frame;

    JPanel equationsPanel;
    ArrayList<JTextField> equationTextFields = new ArrayList<>();
    ArrayList<Box> equationBoxes = new ArrayList<>();
    JButton loadBtn;

    JPanel parametersPanel;
    ArrayList<JFormattedTextField> parameterValues = new ArrayList<>();

    JPanel initialValuesPanel;
    ArrayList<JFormattedTextField> initialValues = new ArrayList<>();

    JPanel solversPanel;
    String[] solverOptions = {"Euler", "Runge-Kutta 4", "Heun"};
    ArrayList<JComboBox<String>> solvers = new ArrayList<>();
    ArrayList<Box> solverBoxes = new ArrayList<>();
    ArrayList<JButton> solverColors = new ArrayList<>();
    JLabel multipleSolversText = new JLabel();
    JComboBox<String> multipleSolversVariable = new JComboBox<>();


    JPanel optionsPanel;
    JFormattedTextField timeStartField;
    JFormattedTextField timeEndField;
    JFormattedTextField timeStepField;
    JTextField analyticSolutionTextField;
    JButton updateBtn;

    JPanel outputPanel;
    JTextArea outputText;

    JPanel graphSettingsPanel = new JPanel();
    ArrayList<JButton> graphSettingsVisibility = new ArrayList<>();
    ArrayList<JButton> graphSettingsColor = new ArrayList<>();

    JPanel loglogPlotPanel;

    ODESystem system = null;
    Function analyticFn = null;
    boolean isSystemLoaded = false;

    LineGraph lineGraph;

    NumberFormatter formatter;

    
    public App() {
        setupFormatter();

        frame = new JFrame("ODE solver");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 745);

        int margin = 2;
        JPanel leftPanel = createTabPanel("Graph", null);
        JPanel leftWrapper = new JPanel(new BorderLayout());
        leftWrapper.add(leftPanel, BorderLayout.CENTER);
        leftWrapper.setBorder(BorderFactory.createEmptyBorder(margin, margin, margin, margin)); // Add spacing
        
        lineGraph = new LineGraph();
        leftPanel.add(lineGraph);

        JPanel rightPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        rightPanel.setPreferredSize(new Dimension(500, 700)); 

        rightPanel.add(createEquationsTab());
        rightPanel.add(createParametersTab());
        rightPanel.add(createInitialValuesTab());
        rightPanel.add(createSolversTab());
        rightPanel.add(createOptionsTab());
        rightPanel.add(createGraphSettingsTab());
        rightPanel.add(createOutputTab());
        rightPanel.add(createLogLogPlotTab());

        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.add(rightPanel, BorderLayout.NORTH);
        rightContainer.setPreferredSize(new Dimension(500, 700));
        rightContainer.setBorder(BorderFactory.createEmptyBorder(margin, margin, margin, margin));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftWrapper, rightContainer);
        splitPane.setResizeWeight(1.0);
        splitPane.setDividerSize(0);

        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.add(splitPane, BorderLayout.CENTER);
        mainContainer.setBorder(BorderFactory.createEmptyBorder(margin, margin, margin, margin)); // Add spacing around the whole layout

        frame.setLayout(new BorderLayout());
        frame.add(mainContainer, BorderLayout.CENTER);

        frame.setVisible(true);
    }
    void updateLineGraph(){
        if (solvers.size() > 1){
            //Solver compare mode
            if (lineGraph.mode == LineGraphMode.Normal){
                switchLineGraphMode(LineGraphMode.SolverCompare);
            }
            lineGraph.setVarColors(getSolverColors());
            lineGraph.setVarVisibility(getSolverVisibility());
        }
        else{
            //Variable mode
            if (lineGraph.mode == LineGraphMode.SolverCompare){
                switchLineGraphMode(LineGraphMode.Normal);
            }
            lineGraph.setVarColors(getVarColors());
            lineGraph.setVarVisibility(getVarVisibility());
        }
    }
    void switchLineGraphMode(LineGraphMode mode){
        lineGraph.mode = mode;
    }
    JPanel createGraphSettingsTab(){
        graphSettingsPanel = new JPanel();
        graphSettingsPanel.setLayout(new BoxLayout(graphSettingsPanel, BoxLayout.Y_AXIS));
        graphSettingsPanel.setBorder(new EmptyBorder(3, 3, 3, 3));
        updateGraphSettingsVariables();
        return createFixedSizeTab("Graph settings", graphSettingsPanel);
    }
    void updateGraphSettingsVariables(){
        graphSettingsVisibility.clear();
        graphSettingsColor.clear();
        graphSettingsPanel.removeAll();
        if (system != null){
            /*
            JToggleButton loglogButton = new JToggleButton("LogLogPlot: disabled");
            loglogButton.setSelected(true);
            loglogButton.addItemListener(e -> {
                if (loglogButton.isSelected()) {
                    loglogButton.setText("LogLogPlot: disabled");
                    lineGraph.setLoglog(false);
                } else {
                    loglogButton.setText("LogLogPlot: enabled");
                    lineGraph.setLoglog(true);
                }
            });
            graphSettingsPanel.add(loglogButton);
            */


            String[] varNames = system.getVariableNames();
            for (int i = 0; i < varNames.length; i++){

                JButton visButton = new JButton("👁");
                visButton.putClientProperty("visible", true);
                visButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e){
                        boolean visible = (boolean)visButton.getClientProperty("visible");
                        visButton.putClientProperty("visible", !visible);
                        if (visible){
                            visButton.setText("\u274C");
                        }
                        else{
                            visButton.setText("👁");
                        }
                        updateLineGraph();
                    }
                });

                JButton colorSquare = new JButton(" ");
                colorSquare.setBackground(Color.RED);
                colorSquare.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e){
                        Color selectedColor = JColorChooser.showDialog(frame, "Pick a Color", colorSquare.getBackground());
                        if (selectedColor != null) {
                            colorSquare.setBackground(selectedColor);
                            updateLineGraph();
                        }
                    }
                });

                JLabel label = new JLabel(varNames[i]);
                label.setPreferredSize(new Dimension(120, 22));

                colorSquare.setMaximumSize(new Dimension(22, 22));
                visButton.setMaximumSize(new Dimension(22, 22));

                Box box = Box.createHorizontalBox();
                box.add(visButton);
                box.add(colorSquare);
                box.add(Box.createVerticalStrut(0));
                box.add(label);

                graphSettingsPanel.add(box);
                graphSettingsVisibility.add(visButton);
                graphSettingsColor.add(colorSquare);
            }
        }
        graphSettingsPanel.revalidate();
        graphSettingsPanel.repaint();
        updateLineGraph();
    }
    JPanel createOutputTab(){
        outputPanel = new JPanel();
        outputPanel.setLayout(new BoxLayout(outputPanel, BoxLayout.Y_AXIS));
        outputPanel.setBorder(new EmptyBorder(3, 3, 3, 3));

        outputText = new JTextArea("");
        outputText.setLineWrap(true);
        outputText.setWrapStyleWord(true);
        outputText.setEditable(false);

        outputPanel.add(outputText);

        return createFixedSizeTab("Output", outputPanel);
    }
    void updateOutputText(String text){
        outputText.setText(text);
        outputPanel.revalidate();
        outputPanel.repaint();
    }
    void setupFormatter(){
        NumberFormat doubleFormat = NumberFormat.getNumberInstance();
        doubleFormat.setGroupingUsed(false);
        doubleFormat.setMaximumFractionDigits(10);
        formatter = new NumberFormatter(doubleFormat);
        formatter.setValueClass(Double.class);
    }
    
    JPanel createLogLogPlotTab(){
        loglogPlotPanel = new JPanel();
        loglogPlotPanel.setLayout(new BoxLayout(loglogPlotPanel, BoxLayout.Y_AXIS));
        loglogPlotPanel.setBorder(new EmptyBorder(3, 3, 3, 3));

        JButton calculateButton = new JButton("Calculate errors and plot");
        calculateButton.addActionListener(e -> {
            LogLogOutput loglog = LogLogPlot.calculate();
            //lineGraph.clear();
            Color[] colors = new Color[6];

            int colId = 0;
            ArrayList<String> labels = new ArrayList<>();
            for (var entry : loglog.solvers.entrySet()) {
                lineGraph.addLine(entry.getValue());
                switch (entry.getKey()){
                    case "Euler":{
                        colors[colId] = Color.BLUE;
                        break;
                    }
                    case "Heun":{
                        colors[colId] = Color.GREEN;
                        break;
                    }
                    case "Runge-Kutta 4":{
                        colors[colId] = Color.ORANGE;
                        break;
                    }
                }
                labels.add(entry.getKey());
                colId += 1;
            }
            for (var entry : loglog.theoreticalLines.entrySet()) {
                lineGraph.addLine(entry.getValue());       
                switch (entry.getKey()){
                    case "O(h)":{
                        colors[colId] = new Color(0.3f, 0.3f, 0.3f);
                        break;
                    }
                    case "O(h^2)":{
                        colors[colId] = new Color(0.6f, 0.6f, 0.6f);
                        break;
                    }
                    case "O(h^4)":{
                        colors[colId] = new Color(0.9f, 0.9f, 0.9f);
                        break;
                    }
                }
                labels.add(entry.getKey());
                colId += 1;
            }
            lineGraph.setVarColors(colors);
            //lineGraph.addLine()
            

            String infoText = String.format(
                "Generated loglog plot for %d solvers, from h = %.2e, to h = %.2e, with %d steps.",
                loglog.solvers.size(),
                LogLogPlot.MIN_H,
                LogLogPlot.MAX_H,
                LogLogPlot.NUM_POINTS
            );
            outputText.setText(infoText);

            JPanel legendPanel = new JPanel();
            legendPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));

            for (int i = 0; i < labels.size(); i++) {
                JLabel colorBox = new JLabel("  ");
                colorBox.setOpaque(true);
                colorBox.setBackground(colors[i]);
                colorBox.setPreferredSize(new Dimension(12, 12));

                JLabel label = new JLabel(labels.get(i));

                JPanel entryPanel = new JPanel();
                entryPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
                entryPanel.add(colorBox);
                entryPanel.add(label);

                legendPanel.add(entryPanel);
            }

            loglogPlotPanel.add(legendPanel);

            loglogPlotPanel.revalidate();
            loglogPlotPanel.repaint();
        });
        loglogPlotPanel.add(calculateButton);

        

        return createFixedSizeTab("Log log plot", loglogPlotPanel);
    }
    void solve(){
        if (system == null){
            return;
        }
        lineGraph.clear();

        double[] paramValues = getParameterValues();
        system.setParams(paramValues);

        double[] initialValues = getInitialValues();
        double[] t_span = getTSpan();
        double stepSize = getTStepSize();

        String oText = "";
        String[] selectedSolvers = getSelectedSolvers();
        Integer selectedVariable = getSelectedVariable();

        for (int i = 0; i < selectedSolvers.length; i++){
            ODESolver solver = null;
            switch (selectedSolvers[i]){
                case "Euler":
                    solver = new EulerSolver();
                    break;
                case "Runge-Kutta 4":
                    solver = new RK4Solver();
                    break;
                case "Heun":
                    solver = new HeunSolver();
                    break;
            }
            ArrayList<Double>[] result = solver.solve(initialValues, t_span, stepSize, system);
            if (lineGraph.mode == LineGraphMode.Normal){
                lineGraph.addMultiVar(result);
            }
            else{
                lineGraph.addSingleVar(result, selectedVariable);
            }

            oText += selectedSolvers[i] + ": ";
            for (int j = 1; j < result.length; j++){
                double val = result[j].get(result[j].size() - 1);
                oText += val + "";
                if (j < result.length - 1){
                    oText += ", ";
                }
            }
            oText += ".\n";
        }
        if (analyticFn != null){
            ArrayList<Double>[] result = new ArrayList[2];
            result[0] = new ArrayList<>();
            result[1] = new ArrayList<>();
            double t = t_span[0];
            while (t < t_span[1]){
                result[0].add(t);
                result[1].add(analyticFn.eval(t, new double[]{}));
                t += stepSize;
            }
            lineGraph.addSingleVar(result, 0);
        }
        updateOutputText(oText);
    }
    Integer getSelectedVariable(){
        if (solvers.size() == 1){
            return null;
        }
        String selected = (String)multipleSolversVariable.getSelectedItem();
        String[] variableNames = system.getVariableNames();
        for (int i = 0; i < variableNames.length; i++){
            if (variableNames[i].equals(selected)){
                return i;
            }
        }
        return 0;
    }
    Color[] getVarColors(){
        Color[] output = new Color[graphSettingsColor.size()];
        for (int i = 0; i < graphSettingsColor.size(); i++){
            output[i] = graphSettingsColor.get(i).getBackground();
        }
        return output;
    }
    boolean[] getVarVisibility(){
        boolean[] output = new boolean[graphSettingsVisibility.size()];
        for (int i = 0; i < graphSettingsVisibility.size(); i++){
            output[i] = (boolean)graphSettingsVisibility.get(i).getClientProperty("visible");
        }
        return output;
    }
    Color[] getSolverColors(){
        Color[] output = new Color[solverColors.size()];
        for (int i = 0; i < solverColors.size(); i++){
            output[i] = solverColors.get(i).getBackground();
        }
        return output;
    }
    boolean[] getSolverVisibility(){
        boolean[] output = new boolean[solvers.size()];
        for (int i = 0; i < solvers.size(); i++){
            output[i] = true;
        }
        return output;
    }
    double[] getTSpan(){
        double[] output = new double[2];
        output[0] = (double)timeStartField.getValue();
        output[1] = (double)timeEndField.getValue();
        return output;
    }
    double getTStepSize(){
        return (double)timeStepField.getValue();
    }
    double[] getInitialValues(){
        double[] output = new double[initialValues.size()];
        for (int i = 0; i < initialValues.size(); i++){
            output[i] = (double)initialValues.get(i).getValue();
        }
        return output;
    }
    double[] getParameterValues(){
        double[] output = new double[parameterValues.size()];
        for (int i = 0; i < parameterValues.size(); i++){
            output[i] = (double)parameterValues.get(i).getValue();
        }
        return output;
    }
    String[] getSelectedSolvers(){
        String[] output = new String[solvers.size()];
        for (int i = 0; i < solvers.size(); i++){
            output[i] = ((String)solvers.get(i).getSelectedItem());
        }
        return output;
    }
    void onSystemLoaded(){
        isSystemLoaded = true;
        updateLoadBtn();
        updateParameters();
        updateInitialValues();
        updateOptions();
        updateSolvers();
    }
    void onSystemFailedToLoad(){
        isSystemLoaded = false;
        updateParameters();
        updateInitialValues();
        updateOptions();
    }
    void onSystemChanged(){
        isSystemLoaded = false;
        updateLoadBtn();
    }
    JPanel createOptionsTab(){
        optionsPanel = new JPanel();
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        optionsPanel.setBorder(new EmptyBorder(3, 3, 3, 3));

        {
            timeStartField = new JFormattedTextField(formatter);
            timeStartField.setValue(0.0);
            timeStartField.setMaximumSize(new Dimension(1000, 22));
            Box box = Box.createHorizontalBox();
            box.add(new JLabel("Time start: "));
            box.add(timeStartField);
            optionsPanel.add(box);
        }
        {
            timeEndField = new JFormattedTextField(formatter);
            timeEndField.setValue(1.0);
            timeEndField.setMaximumSize(new Dimension(1000, 22));
            Box box = Box.createHorizontalBox();
            box.add(new JLabel("Time end:  "));
            box.add(timeEndField);
            optionsPanel.add(box);
        }
        {
            timeStepField = new JFormattedTextField(formatter);
            timeStepField.setValue(0.01);
            timeStepField.setMaximumSize(new Dimension(1000, 22));
            Box box = Box.createHorizontalBox();
            box.add(new JLabel("Time step: "));
            box.add(timeStepField);
            optionsPanel.add(box);
        }
        {
            JLabel analyticSolutionLabel = new JLabel("Analytical solution:");
            analyticSolutionTextField = new JTextField(20);
            analyticSolutionTextField.setMaximumSize(new Dimension(1000, 22));
            optionsPanel.add(analyticSolutionLabel);
            optionsPanel.add(analyticSolutionTextField);
        }
        updateBtn = new JButton("Update");
        updateBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        updateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                String analyticSolution = analyticSolutionTextField.getText();
                if (analyticSolution != null && !analyticSolution.trim().isEmpty()) {
                    ODEParser parser = new ODEParser();
                    try{
                        analyticFn = parser.parseAnalyticSolution(analyticSolution);
                    }
                    catch (ParseError parseError){
                        analyticFn = null;
                        JOptionPane.showMessageDialog(null, parseError.toString(), "Error!", JOptionPane.ERROR_MESSAGE);
                    }
                }
                solve();
            }
        });
        optionsPanel.add(updateBtn);

        updateOptions();
        return createFixedSizeTab("Options", optionsPanel);
    }
    void updateOptions(){
        updateBtn.setEnabled(system != null);
    }
    JPanel createSolversTab(){
        solversPanel = new JPanel();
        solversPanel.setLayout(new BoxLayout(solversPanel, BoxLayout.Y_AXIS));
        solversPanel.setBorder(new EmptyBorder(3, 3, 3, 3));
        addSolver();

        JButton btn = new JButton("Add solver");
        btn.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                addSolver();
                solversPanel.revalidate();
                solversPanel.repaint();
            }
        });
        solversPanel.add(btn);

        Box box = Box.createHorizontalBox();

        multipleSolversText = new JLabel("");
        multipleSolversText.setAlignmentY(Component.LEFT_ALIGNMENT); 
        multipleSolversText.setHorizontalAlignment(0);
        multipleSolversVariable = new JComboBox<>();
        multipleSolversVariable.setVisible(false);
        box.add(multipleSolversText);

        solversPanel.add(box);
        solversPanel.add(multipleSolversVariable);

        return createFixedSizeTab("Solvers", solversPanel);
    }
    void updateSolvers(){
        updateLineGraph();

        if (solvers.size() > 1 && system != null){
            multipleSolversText.setText("Select the variable to compare between solvers:");
            multipleSolversVariable.setVisible(true);
            multipleSolversVariable.setModel(new DefaultComboBoxModel<>(system.getVariableNames()));
            multipleSolversVariable.setMaximumSize(new Dimension(1000, 22));
        }
        else{
            multipleSolversText.setText("");
            multipleSolversVariable.setVisible(false);
        }
    }
    void addSolver(){
        if (this.solverBoxes.size() >= solverOptions.length){
            return;
        }
        int solverId = this.solverBoxes.size();

        Box box = Box.createHorizontalBox();
        JButton delBtn = new JButton("\u274C");
        delBtn.setMaximumSize(new Dimension(22, 22));
        
        JButton colorSquare = new JButton(" ");
        colorSquare.setBackground(Color.RED);
        colorSquare.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                Color selectedColor = JColorChooser.showDialog(frame, "Pick a Color", colorSquare.getBackground());
                if (selectedColor != null) {
                    colorSquare.setBackground(selectedColor);
                    updateLineGraph();
                }
            }
        });
        colorSquare.setMaximumSize(new Dimension(22, 22));


        JComboBox<String> comboBox = new JComboBox<>(solverOptions);
        comboBox.setMaximumSize(new Dimension(1000, 22));
        comboBox.putClientProperty("id", solverId);
        comboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateSolvers();
            }
        });

        delBtn.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                removeSolver(comboBox);
            }
        });


        box.add(delBtn);
        box.add(colorSquare);
        box.add(comboBox);
        solversPanel.add(box, this.solverBoxes.size());

        this.solvers.add(comboBox);
        this.solverBoxes.add(box);
        this.solverColors.add(colorSquare);
        updateSolvers();
    }
    void removeSolver(JComboBox<String> comboBox){
        if (this.solverBoxes.size() == 1){
            return;
        }
        int index = (int)comboBox.getClientProperty("id");
        solversPanel.remove(this.solverBoxes.get(index));
        solversPanel.revalidate();
        solversPanel.repaint();
        this.solvers.remove(index);
        this.solverBoxes.remove(index);
        this.solverColors.remove(index);

        for (int i = 0; i < this.solvers.size(); i++){
            this.solvers.get(i).putClientProperty("id", i);
        }
        updateSolvers();
    }
    JPanel createInitialValuesTab(){
        initialValuesPanel = new JPanel();
        initialValuesPanel.setLayout(new BoxLayout(initialValuesPanel, BoxLayout.Y_AXIS));
        initialValuesPanel.setBorder(new EmptyBorder(3, 3, 3, 3));
        updateInitialValues();
        return createFixedSizeTab("Initial values", initialValuesPanel);
    }
    void updateInitialValues(){
        initialValues.clear();
        initialValuesPanel.removeAll();
        if (system != null){
            String[] varNames = system.getVariableNames();

            for (int i = 0; i < varNames.length; i++){
                JFormattedTextField textField = new JFormattedTextField(formatter);
                textField.setValue(0.0);
                JLabel label = new JLabel(varNames[i]);
                textField.setMaximumSize(new Dimension(1000, 22));
                label.setPreferredSize(new Dimension(100, 22));

                Box box = Box.createHorizontalBox();
                box.add(label);
                box.add(textField);
                initialValuesPanel.add(box);

                initialValues.add(textField);
            }
        }
        initialValuesPanel.revalidate();
        initialValuesPanel.repaint();
        updateGraphSettingsVariables();
    }
    JPanel createParametersTab(){
        parametersPanel = new JPanel();
        parametersPanel.setLayout(new BoxLayout(parametersPanel, BoxLayout.Y_AXIS));
        parametersPanel.setBorder(new EmptyBorder(3, 3, 3, 3));
        updateParameters();
        return createFixedSizeTab("Parameters", parametersPanel);
    }
    void updateParameters(){
        parameterValues.clear();
        parametersPanel.removeAll();
        if (system != null){
            String[] paramNames = system.getParamNames();

            for (int i = 0; i < paramNames.length; i++){
                JFormattedTextField textField = new JFormattedTextField(formatter);
                textField.setValue(0.0);
                JLabel label = new JLabel(paramNames[i]);
                textField.setMaximumSize(new Dimension(1000, 22));
                label.setPreferredSize(new Dimension(100, 22));

                
                Box box = Box.createHorizontalBox();
                box.add(label);
                box.add(textField);
                parametersPanel.add(box);

                parameterValues.add(textField);
            }
        }
        parametersPanel.revalidate();
        parametersPanel.repaint();
    }
    JPanel createEquationsTab(){
        equationsPanel = new JPanel();
        equationsPanel.setLayout(new BoxLayout(equationsPanel, BoxLayout.Y_AXIS));
        equationsPanel.setBorder(new EmptyBorder(3, 3, 3, 3));
        
        addEquationTextField();

        JButton btn = new JButton("Add equation");
        btn.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                addEquationTextField();
                onSystemChanged();
                equationsPanel.revalidate();
                equationsPanel.repaint();
            }
        });
        equationsPanel.add(btn);
        loadBtn = new JButton("Load");
        loadBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String[] equations = new String[equationTextFields.size()];
                for (int i = 0; i < equationTextFields.size(); i++){
                    equations[i] = equationTextFields.get(i).getText();
                }
                ODEParser parser = new ODEParser();
                try{
                    system = parser.parse(equations);
                    onSystemLoaded();
                }
                catch (ParseError parseError){
                    system = null;
                    onSystemFailedToLoad();
                    JOptionPane.showMessageDialog(null, parseError.toString(), "Error!", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        equationsPanel.add(loadBtn);

        return createFixedSizeTab("Equations", equationsPanel);
    }
    void updateLoadBtn(){
        if (isSystemLoaded){
            loadBtn.setText("Loaded");
            loadBtn.setEnabled(false);
        }
        else{
            loadBtn.setText("Load");
            loadBtn.setEnabled(true);
        }
        equationsPanel.revalidate();
        equationsPanel.repaint();
    }
    void addEquationTextField(){
        if (this.equationBoxes.size() >= 4){
            return;
        }
        int eqId = this.equationBoxes.size();

        Box box = Box.createHorizontalBox();
        JButton delBtn = new JButton("\u274C");
        delBtn.setPreferredSize(new Dimension(30, 30));

        JTextField textField = new JTextField(20);
        textField.setMaximumSize(new Dimension(1000, 22));
        textField.putClientProperty("id", eqId);

        textField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                handleChange();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                handleChange();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                handleChange();
            }
            private void handleChange() {
                onSystemChanged();
            }
        });
        delBtn.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                removeEquationTextField(textField);
                onSystemChanged();
            }
        });


        box.add(delBtn);
        box.add(textField);
        equationsPanel.add(box, this.equationBoxes.size());

        this.equationTextFields.add(textField);
        this.equationBoxes.add(box);
    }
    void removeEquationTextField(JTextField textField){
        if (this.equationBoxes.size() == 1){
            return;
        }
        int index = (int)textField.getClientProperty("id");
        equationsPanel.remove(this.equationBoxes.get(index));
        equationsPanel.revalidate();
        equationsPanel.repaint();
        this.equationTextFields.remove(index);
        this.equationBoxes.remove(index);

        for (int i = 0; i < this.equationTextFields.size(); i++){
            this.equationTextFields.get(i).putClientProperty("id", i);
        }
    }
    private static JPanel createTabPanel(String title, String content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(Color.DARK_GRAY);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setPreferredSize(new Dimension(100, 25));

        JTextArea contentArea = new JTextArea(content);
        contentArea.setEditable(false);
        contentArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(contentArea, BorderLayout.CENTER);

        return panel;
    }

    private static JPanel createFixedSizeTab(String title, JPanel content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        panel.setPreferredSize(new Dimension(300, 150));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(Color.DARK_GRAY);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setPreferredSize(new Dimension(300, 25));

        panel.add(titleLabel, BorderLayout.NORTH);
        if (content != null){
            JPanel contentPanel = new JPanel();
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
            contentPanel.add(content);
            panel.add(content, BorderLayout.CENTER);
        }

        return panel;
    }
}
