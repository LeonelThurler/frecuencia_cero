//==========================================================\\
// FrecuenciaCero class, extends JApplet.
// Originated 7/1/2011 by M. Williamsen
// Plots complex frequency response from S-domain
// transfer function coefficients in entry fields.
// Will multiply lists of polynomials and collect terms.
// May be run in a browser, appletviewer, or standalone.
// Implements Java Swing user interface.
// Version 2.2.1, 12/23/2014
// http://www.williamsonic.com

//==========================================================\\
import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.text.*;
import java.util.*;

// main class for this applet
//==========================================================\\
public class FrecuenciaCero extends JApplet
{
    // information strings
    private static final String versionStr   =
    "S-Domain Bode/Nyquist Plot v. 2.2.1;  by M. Williamsen 12/23/2014";
    private static final String infoStr[][]  =
    {
        {"numerator",   "String",      "Polynomial coefficients or list of polynomials."},
        {"denominator", "String",      "Polynomial coefficients or list of polynomials."},
        {"startFreq",   "Real number", "Frequency at left edge of plot."},
        {"decades",     "Integer",     "Number of decades to plot."},
        {"units",       "String",      "Hz or radians."},
    };
    
    // GUI components
    PlotCanvas    theCanvas;
    PolarCanvas   thePolar;
    ImpulseCanvas theImpulse;
    PlotPanel     thePanel;
    PlotData      theData;
    JTabbedPane   thePane;
    
    // instance variables
    String numStr;      // numerator coefficients
    String denStr;      // denominator coefficients
    String startStr;    // plot start frequency
    String decadStr;    // number of decades to plot
    String unitsStr;    // units of Hz or radians/second
    
    // Set look & feel to match local OS, before drawing anything.
    private void setLAF()
    {
        String theLAF = UIManager.getSystemLookAndFeelClassName();
        // System.out.println("Local look & feel: " + theLAF);
        try{UIManager.setLookAndFeel(theLAF);}
        catch(UnsupportedLookAndFeelException e)
            {System.out.println("UnsupportedLookAndFeelException.");}
        catch(Exception e)
            {System.out.println("Failed to set Look And Feel.");}
    }
    
    // default constructor, needed for browsers and appletviewer
    public FrecuenciaCero()
    {
        // Set the local look & feel before drawing anything.
        setLAF();
    }

    // construct FrecuenciaCero instance for standalone execution
    public FrecuenciaCero(String args[])
    {
        // preset to default values (2nd order notch filter)
        numStr   = "39478412.6";
        denStr   = "1,12566.37,39478412.6";
        startStr = "100";
        decadStr = "2";
        unitsStr = "Hz";

        // accept command line arguments if present
        switch (args.length)
        {
        case 5:
            unitsStr = args[4];
        case 4:
            decadStr = args[3];
        case 3:
            startStr = args[2];
        case 2:
            denStr   = args[1];
        case 1:
            numStr   = args[0];
            break;
        default:
            System.out.println("usage: java -cp FrecuenciaCero.jar FrecuenciaCero numCoeff denCoeff [startFreq [2|3|4 [Hz|rad]]]");
            break;
        }

        // Set look & feel to match local OS.
        setLAF();        
    }

    // main entry point for standalone execution
    public static void main(String args[])
    {
        // construct an instance of this applet
        final FrecuenciaCero thePlot = new FrecuenciaCero(args);
        thePlot.init();

        // construct window frame to run applet
        JFrame theFrame = new JFrame("Frecuencia Cero - Respuesta en frecuencia");
        theFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        theFrame.getContentPane().add(thePlot);
        theFrame.setSize(760, 690);
        theFrame.setLocationRelativeTo(null);
        theFrame.setVisible(true);
        thePlot.start();
    }
        
    // initialization code
    public void init()
    {
        // obtain applet parameters from HTML
        if (null == numStr)     {numStr   = getParameter("numerator");}
        if (null == denStr)     {denStr   = getParameter("denominator");}
        if (null == startStr)   {startStr = getParameter("startFreq");}
        if (null == decadStr)   {decadStr = getParameter("decades");}
        if (null == unitsStr)   {unitsStr = getParameter("units");}

        // Show version info on console
        System.out.println(versionStr);
        
        // add GUI component for the gain plot and the six buttons
        getContentPane().setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        theCanvas = new PlotCanvas(this);
        thePanel  = new PlotPanel(this);
        getContentPane().add(theCanvas);
        getContentPane().add(thePanel);
    }
    
    // start the applet
    public void start()
    {
        // draw plot for the first time
        thePanel.doPlot();
    }

    // implement some applet methods    
    public String getAppletInfo(){return versionStr;}
    public String[][] getParameterInfo(){return infoStr;}
}

//==========================================================\\
// component subclass to hold Bode plot area
class PlotCanvas extends JPanel
{
    // instance data members
    private final FrecuenciaCero theApp;

    // constructor with one arg, a reference to the parent
    PlotCanvas(FrecuenciaCero anApp)
    {
        // keep reference to parent
        theApp = anApp;
        
        // required to allow look and feel to show through
        setOpaque(false);
        setPreferredSize(new Dimension(725, 325));
    }

    // draw the plot area as needed
    public void paint(Graphics g)
    {
        if (null != theApp.theData) {theApp.theData.paintPlot(g);}
    }    
}

//==========================================================\\
// component subclass to hold Nyquist (polar) plot
class PolarCanvas extends JPanel
{
    // instance data members
    private final FrecuenciaCero theApp;
    
    // constructor with one arg, a reference to the parent
    PolarCanvas(FrecuenciaCero anApp)
    {
        // keep reference to parent
        theApp = anApp;
        
        // required to allow look and feel to show through
        setOpaque(false);
        setPreferredSize(new Dimension(725, 325));
    }
    
    // draw the plot area as needed
    public void paint(Graphics g)
    {
        if (null != theApp.theData) {theApp.theData.paintPolar(g);}
    }    
}

//==========================================================\\
// component subclass to hold impulse and step function plots
class ImpulseCanvas extends JPanel
{
    // instance data members
    private final FrecuenciaCero theApp;
    
    // constructor with one arg, a reference to the parent
    ImpulseCanvas(FrecuenciaCero anApp)
    {
        // keep reference to parent
        theApp = anApp;
        
        // required to allow look and feel to show through
        setOpaque(false);
        setPreferredSize(new Dimension(725, 325));
    }
    
    // draw the plot area as needed
    public void paint(Graphics g)
    {
        if (null != theApp.theData) {theApp.theData.paintImpulse(g);}
    }
}

//==========================================================\\
// component to hold GUI controls
class PlotPanel extends JPanel
implements ActionListener
{
    // reference to the applet
    private final FrecuenciaCero theApp;

    // Hidden data fields. They keep the same names used by doPlot() and by
    // PlotData, but they are not shown to the user: the six buttons load
    // the transfer-function coefficients for each component.
    final JTextField numField;
    final JTextField denField;
    final JTextField startField;
    final JTextArea resultsArea;
    final JComboBox decadesCombo;
    final JComboBox unitsCombo;

    // Text shown in the results area for the selected component.
    private String currentName = "Resistor (R)";
    private String currentFormula = "H(s) = 1";
    private String currentNote = "Respuesta plana en 0 dB.";

    // Quiz state and controls
    private static final int QUIZ_LENGTH = 6;
    private final java.util.Random quizRandom = new java.util.Random();
    private boolean quizMode = false;
    private int quizCurrent = -1;
    private int quizLast = -1;
    private int quizAttempt = 0;
    private int quizCorrect = 0;
    private int quizWrong = 0;
    private boolean quizAnswered = false;
    private final JButton quizButton;
    private final JButton nextButton;
    private final JLabel scoreLabel;

    private static final String QUIZ_NAMES[] =
    {
        "Resistor (R)", "Capacitor (C)", "Inductor (L)",
        "Filtro pasa-bajos", "Filtro pasa-altos", "Filtro pasa-banda"
    };
    private static final String QUIZ_NOTES[] =
    {
        "El resistor tiene respuesta plana: 0 dB en todo el rango.",
        "El capacitor tiene ganancia proporcional a 1/f: cae 20 dB por d\u00E9cada.",
        "El inductor tiene ganancia proporcional a f: sube 20 dB por d\u00E9cada.",
        "El pasa-bajos deja pasar los graves y cae 20 dB por d\u00E9cada despu\u00E9s de fc; en fc vale -3 dB.",
        "El pasa-altos aten\u00FAa los graves y se aplana en 0 dB hacia los agudos; en fc vale -3 dB.",
        "El pasa-banda es una campana centrada en f0: m\u00E1ximo 0 dB y ca\u00EDda a los costados."
    };

    // constructor with one argument, a reference to the parent
    PlotPanel(FrecuenciaCero anApp)
    {
        theApp = anApp;
        setPreferredSize(new Dimension(725, 245));
        setLayout(new BorderLayout(8, 8));

        // required to allow look and feel to show through
        setOpaque(false);

        // hidden text fields (kept because doPlot() and PlotData read them)
        numField = new JTextField(theApp.numStr, 18);
        denField = new JTextField(theApp.denStr, 18);
        startField = new JTextField(theApp.startStr, 6);

        // hidden choice control for decades
        String decadesList[] = {"2 Decades", "3 Decades", "4 Decades"};
        decadesCombo = new JComboBox(decadesList);
        decadesCombo.setOpaque(false);

        // hidden choice control for units
        String unitsList[] = {"rad/sec", "Hz"};
        unitsCombo = new JComboBox(unitsList);
        unitsCombo.setOpaque(false);

        // six buttons, one per component
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new GridLayout(2, 3, 8, 8));
        String buttonLabels[] =
            {"Resistor (R)", "Capacitor (C)", "Inductor (L)",
             "Pasa-bajos", "Pasa-altos", "Pasa-banda"};
        int index;
        for (index = 0; index < buttonLabels.length; index++)
        {
            JButton aButton = new JButton(buttonLabels[index]);
            aButton.setActionCommand(String.valueOf(index));
            aButton.addActionListener(this);
            aButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
            buttonPanel.add(aButton);
        }

        // mode bar: start/leave the quiz, advance, and show the score
        quizButton = new JButton("Iniciar quiz");
        quizButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        quizButton.addActionListener(this);
        nextButton = new JButton("Siguiente");
        nextButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nextButton.addActionListener(this);
        nextButton.setVisible(false);
        scoreLabel = new JLabel("");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel modePanel = new JPanel();
        modePanel.setOpaque(false);
        modePanel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 2));
        modePanel.add(quizButton);
        modePanel.add(nextButton);
        modePanel.add(scoreLabel);

        JPanel northPanel = new JPanel();
        northPanel.setOpaque(false);
        northPanel.setLayout(new BorderLayout(4, 4));
        northPanel.add(modePanel, BorderLayout.NORTH);
        northPanel.add(buttonPanel, BorderLayout.CENTER);
        add(northPanel, BorderLayout.NORTH);

        // static text area with a short description of the response
        resultsArea = new JTextArea("Seleccione un componente.");
        resultsArea.setEditable(false);
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
        resultsArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        resultsArea.setBorder(BorderFactory.createEtchedBorder());
        add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        // start with the low-pass filter so the first plot is meaningful
        applyPreset(3);
    }
    
    // handle button click events
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == quizButton)
        {
            if (quizMode) {endQuiz();}
            else {startQuiz();}
            return;
        }
        if (e.getSource() == nextButton)
        {
            nextQuestion();
            return;
        }

        int which = 0;
        try{which = Integer.parseInt(e.getActionCommand());}
        catch(NumberFormatException ex){which = 0;}

        if (quizMode)
        {
            answerQuestion(which);
        }
        else
        {
            applyPreset(which);
            doPlot();
        }
    }

    // load the transfer-function coefficients for one of the six components
    void applyPreset(int which)
    {
        switch (which)
        {
        case 0: // Resistor
            theApp.numStr = "1";
            theApp.denStr = "1";
            currentName = "Resistor (R)";
            currentFormula = "H(s) = 1";
            currentNote = "Respuesta plana: 0 dB en todo el rango.";
            break;
        case 1: // Capacitor
            theApp.numStr = "1";
            theApp.denStr = "0.000159155,0";
            currentName = "Capacitor (C)";
            currentFormula = "H(s) = 1 / (sRC)   con RC = 1/\u03C9c";
            currentNote = "Ganancia proporcional a 1/f: cae 20 dB por d\u00E9cada.";
            break;
        case 2: // Inductor
            theApp.numStr = "0.000159155,0";
            theApp.denStr = "1";
            currentName = "Inductor (L)";
            currentFormula = "H(s) = sL/R   con L/R = 1/\u03C9c";
            currentNote = "Ganancia proporcional a f: sube 20 dB por d\u00E9cada.";
            break;
        case 3: // Low-pass
            theApp.numStr = "6283.185";
            theApp.denStr = "1,6283.185";
            currentName = "Filtro pasa-bajos (fc = 1 kHz)";
            currentFormula = "H(s) = \u03C9c / (s + \u03C9c)";
            currentNote = "0 dB en continua; -3 dB en fc; cae 20 dB por d\u00E9cada.";
            break;
        case 4: // High-pass
            theApp.numStr = "1,0";
            theApp.denStr = "1,6283.185";
            currentName = "Filtro pasa-altos (fc = 1 kHz)";
            currentFormula = "H(s) = s / (s + \u03C9c)";
            currentNote = "0 dB en alta frecuencia; -3 dB en fc; cae 20 dB por d\u00E9cada hacia los graves.";
            break;
        case 5: // Band-pass
            theApp.numStr = "3141.59,0";
            theApp.denStr = "1,3141.59,157913670";
            currentName = "Filtro pasa-banda (f0 = 2 kHz, Q = 4)";
            currentFormula = "H(s) = (\u03C90/Q)s / (s\u00B2 + (\u03C90/Q)s + \u03C90\u00B2)";
            currentNote = "0 dB en f0; la campana se angosta al crecer Q.";
            break;
        default:
            return;
        }

        // every component uses the same logarithmic window: 10 Hz, 4 decades
        theApp.startStr = "10";
        theApp.decadStr = "4";
        theApp.unitsStr = "Hz";

        numField.setText(theApp.numStr);
        denField.setText(theApp.denStr);
        startField.setText(theApp.startStr);
        decadesCombo.setSelectedIndex(2);
        unitsCombo.setSelectedItem("Hz");
    }

    // ---------------------------------------------------------------- quiz
    private void startQuiz()
    {
        quizMode = true;
        quizAnswered = false;
        quizAttempt = 0;
        quizCorrect = 0;
        quizWrong = 0;
        quizLast = -1;

        quizButton.setText("Salir del quiz");
        nextButton.setVisible(false);
        askQuestion();
    }

    private void askQuestion()
    {
        quizAnswered = false;

        // any of the six components can appear in any question
        int comp = quizRandom.nextInt(QUIZ_LENGTH);
        if (quizAttempt > 0 && comp == quizLast)
        {comp = (comp + 1) % QUIZ_LENGTH;}
        quizCurrent = comp;
        quizLast = comp;
        quizAttempt++;

        generateRandomCurve(comp);
        doPlot(false);   // draw the curve without revealing its formula

        StringBuffer sb = new StringBuffer();
        sb.append("Pregunta ").append(quizAttempt).append(" de ").append(QUIZ_LENGTH);
        sb.append("\n\u00BFQu\u00E9 componente produce esta respuesta en frecuencia?\n\n");
        sb.append("Eleg\u00ED una de las seis opciones.");
        resultsArea.setText(sb.toString());
        resultsArea.setCaretPosition(0);
        scoreLabel.setText("Aciertos: " + quizCorrect + " / " + QUIZ_LENGTH);
        nextButton.setText("Siguiente");
        nextButton.setVisible(false);
    }

    private void answerQuestion(int chosen)
    {
        if (quizAnswered) {return;}
        quizAnswered = true;
        int expected = quizCurrent;

        StringBuffer sb = new StringBuffer();
        if (chosen == expected)
        {
            quizCorrect++;
            sb.append("\u00A1Correcto!\n\n");
        }
        else
        {
            quizWrong++;
            sb.append("Incorrecto.\n\n");
            sb.append("Elegiste: ").append(QUIZ_NAMES[chosen]).append('\n');
        }
        sb.append("Respuesta correcta: ").append(QUIZ_NAMES[expected]).append("\n\n");
        sb.append(QUIZ_NOTES[expected]);
        resultsArea.setText(sb.toString());
        resultsArea.setCaretPosition(0);
        scoreLabel.setText("Aciertos: " + quizCorrect + " / " + QUIZ_LENGTH);

        nextButton.setText((quizAttempt >= QUIZ_LENGTH) ? "Ver resultado" : "Siguiente");
        nextButton.setVisible(true);
    }

    private void nextQuestion()
    {
        if (!quizMode) {return;}
        if (quizAttempt >= QUIZ_LENGTH)
        {finishQuiz();}
        else
        {askQuestion();}
    }

    private void finishQuiz()
    {
        quizMode = false;
        quizButton.setText("Iniciar quiz");
        nextButton.setVisible(false);
        scoreLabel.setText("");

        StringBuffer sb = new StringBuffer();
        sb.append("Fin del quiz\n\n");
        sb.append("Acertaste ").append(quizCorrect).append(" de ")
          .append(QUIZ_LENGTH).append(".\n");
        sb.append("Fallaste ").append(quizWrong).append(".\n\n");
        if (0 == quizWrong)
        {sb.append("\u00A1Perfecto! Acertaste las seis.");}
        else if (quizWrong <= 2)
        {sb.append("Muy bien. Repas\u00E1 las que fallaste y volv\u00E9 a intentarlo.");}
        else
        {sb.append("Conviene repasar las formas b\u00E1sicas: recta plana, recta que sube, recta que baja, meseta, curva que sube y campana.");}
        resultsArea.setText(sb.toString());
        resultsArea.setCaretPosition(0);
    }

    private void endQuiz()
    {
        quizMode = false;
        quizButton.setText("Iniciar quiz");
        nextButton.setVisible(false);
        scoreLabel.setText("");
        int answered = quizAttempt - (quizAnswered ? 0 : 1);
        if (answered < 0) {answered = 0;}
        resultsArea.setText("Quiz cancelado.\n\nAciertos: " + quizCorrect
            + " de " + answered + " respondidas.");
        resultsArea.setCaretPosition(0);
    }

    // build a random transfer function for one component
    private void generateRandomCurve(int which)
    {
        double fRef, fc, wc, f0, w0, q, bw;
        switch (which)
        {
        case 0: // Resistor
            theApp.numStr = "1";
            theApp.denStr = "1";
            break;
        case 1: // Capacitor: 0 dB crossing at fRef
            fRef = randomLogFreq(50.0, 20000.0);
            theApp.numStr = "1";
            theApp.denStr = Double.toString(1.0/(2.0*Math.PI*fRef)) + ",0";
            break;
        case 2: // Inductor: 0 dB crossing at fRef
            fRef = randomLogFreq(50.0, 20000.0);
            theApp.numStr = Double.toString(1.0/(2.0*Math.PI*fRef)) + ",0";
            theApp.denStr = "1";
            break;
        case 3: // Low-pass
            fc = randomLogFreq(100.0, 8000.0);
            wc = 2.0*Math.PI*fc;
            theApp.numStr = Double.toString(wc);
            theApp.denStr = "1," + Double.toString(wc);
            break;
        case 4: // High-pass
            fc = randomLogFreq(100.0, 8000.0);
            wc = 2.0*Math.PI*fc;
            theApp.numStr = "1,0";
            theApp.denStr = "1," + Double.toString(wc);
            break;
        case 5: // Band-pass
            f0 = randomLogFreq(300.0, 6000.0);
            q = 2.0 + 4.0*quizRandom.nextDouble();
            w0 = 2.0*Math.PI*f0;
            bw = w0/q;
            theApp.numStr = Double.toString(bw) + ",0";
            theApp.denStr = "1," + Double.toString(bw) + "," + Double.toString(w0*w0);
            break;
        default:
            theApp.numStr = "1";
            theApp.denStr = "1";
            break;
        }

        theApp.startStr = "10";
        theApp.decadStr = "4";
        theApp.unitsStr = "Hz";
        numField.setText(theApp.numStr);
        denField.setText(theApp.denStr);
        startField.setText(theApp.startStr);
        decadesCombo.setSelectedIndex(2);
        unitsCombo.setSelectedItem("Hz");
    }

    private double randomLogFreq(double min, double max)
    {
        double a = Math.log(min);
        double b = Math.log(max);
        return Math.exp(a + (b - a)*quizRandom.nextDouble());
    }

    // show a short summary instead of the full table of 601 frequencies
    void showResult()
    {
        StringBuffer theBuff = new StringBuffer();
        theBuff.append(currentName).append('\n');
        theBuff.append(currentFormula).append('\n');
        theBuff.append("Ganancia en dB: 20 log10 |H(f)|\n\n");
        theBuff.append(currentNote).append('\n');
        theBuff.append("Rango: ").append(startField.getText());
        theBuff.append(" Hz a ").append(
            new java.text.DecimalFormat("#.####").format(
                Double.parseDouble(startField.getText()) * 10000.0));
        theBuff.append(" Hz (4 d\u00E9cadas, eje logar\u00EDtmico).");
        resultsArea.setText(theBuff.toString());
        resultsArea.setCaretPosition(0);
    }
    
    void doPlot()
    {
        doPlot(true);
    }

    void doPlot(boolean showSummary)
    {
        // build polynomial objects for numerator and denominator
        double[] numCoeff;
        double[] denCoeff;
        double startFreq;
        
        // get user input from numerator text field
        theApp.numStr = numField.getText();
        try{numCoeff = Polynomial.convertPolyList(theApp.numStr);}
        catch(NumberFormatException e)
        {
            resultsArea.setText("Couldn't parse numerator: " + theApp.numStr);
            System.out.println("Couldn't parse numerator: " + theApp.numStr);
            return;
        }
        
        // get user input from denominator text field
        theApp.denStr = denField.getText();
        try{denCoeff = Polynomial.convertPolyList(theApp.denStr);}
        catch(NumberFormatException e)
        {
            resultsArea.setText("Couldn't parse denominator: "+theApp.denStr);
            System.out.println("Couldn't parse denominator: "+theApp.denStr);
            return;
        }
        if ((1 == denCoeff.length) && (0 == denCoeff[0]))
        {
            resultsArea.setText("Denominator can't be zero: "+theApp.denStr);
            System.out.println("Denominator can't be zero: "+theApp.denStr);
            return;
        }
        
        // get user input from start freq text field
        theApp.startStr = startField.getText();
        try{startFreq = Double.parseDouble(theApp.startStr);}
        catch(NumberFormatException e)
        {
            resultsArea.setText("Couldn't parse start freq: "+theApp.startStr);
            System.out.println("Couldn't parse start freq: "+theApp.startStr);
            return;
        }
        if (0.0 == startFreq)
        {
            resultsArea.setText("Start freq can't be zero: "+theApp.startStr);
            System.out.println("Start freq can't be zero: "+theApp.startStr);
            return;
        }
        
        // check units of frequency
        boolean unitsHz = false;
        int theItem = theApp.thePanel.unitsCombo.getSelectedIndex();
        if (1 == theItem) {unitsHz = true;}
        
        // if no problems, show results on console
        System.out.print(">>Numerator: ");
        Polynomial.showArray(numCoeff);
        System.out.print("Denominator: ");
        Polynomial.showArray(denCoeff);
        System.out.println("Start freq.: " + startFreq + ' ' + (unitsHz? "Hz": "rad/sec"));
        
        
        // calculate transfer function results
        theApp.theData = new PlotData(theApp, startFreq, unitsHz, numCoeff, denCoeff);
        if (showSummary) {showResult();}

        // ask the plot to redraw itself with new data
        theApp.theCanvas.repaint();
    }    
}

//==========================================================\\
// container for complex frequency response
class PlotData
{
    private final FrecuenciaCero theApp;
    final double startFreq;
    final boolean unitsHz;
    final int theRange;
    final int numDecades;

    Complex[] theResult;
    double[] theFreqs;
    double maxReal;
    double minReal;
    double maxImag;
    double minImag;
    
    double[] impulseOutput;
    double[] stepFcnOutput;
    double maxImpulse;
    double minImpulse;
    double maxStepFcn;
    double minStepFcn;
    
    PlotData(FrecuenciaCero anApp, double aFreq, boolean wantHz, double[] numCoeff, double[] denCoeff)
    {
        // copy input parameters
        theApp = anApp;
        startFreq = aFreq;
        unitsHz = wantHz;

        // check number of decades from combo control
        int theItem = theApp.thePanel.decadesCombo.getSelectedIndex();
		switch (theItem)
		{
		case 0: theRange = 300; numDecades = 2; break;
		case 1: theRange = 200; numDecades = 3; break;
		case 2: theRange = 150; numDecades = 4; break;
		default: theRange = 300; numDecades = 2; break;
		}
        
        // check units for frequency
        double freqFactor = 1.;
        if (unitsHz) {freqFactor = 2. * Math.PI;}
        
        // initialize list of frequencies to plot
        int index;
        theFreqs = new double[601];
        theFreqs[0] = startFreq * freqFactor;
        for (index = 1; index < 601; index++)
        {
            // find next frequency in rad/sec as a ratio
            theFreqs[index] = Math.pow(10.0, 1.0/theRange)*theFreqs[index-1]; 
        }
        
        // calculate complex response at each plot frequency
        computePlot(numCoeff, denCoeff);
        computeImpulse(numCoeff, denCoeff);
    }
    
    StringBuffer getResult()
    {
        // copy transfer function results to text buffer
        int index;
        StringBuffer theBuff;
        if (unitsHz) {theBuff = new StringBuffer("Freq. (Hz)");}
        else {theBuff = new StringBuffer("Freq. (rad/sec)");}
        theBuff.append("\tComplex Resp.\n");
        
        // always use scientific notation to 6 sig. figs.
        final DecimalFormat theFormat = new DecimalFormat("#.######E0");
        for (index = 0; index < theResult.length; index++)
        {   
            // first column in frequency in chosen units
            double aFreq = theFreqs[index];
            if (unitsHz) {aFreq /= (2. * Math.PI);}
            theBuff.append(theFormat.format(aFreq));
            
            // second column is complex response
            theBuff.append('\t');
            theBuff.append(theResult[index].toString());
            theBuff.append('\n');
        }
        return theBuff;
    }
    
    StringBuffer getImpulse()
    {
        // scientific notation, 6 sig. figs.
        final DecimalFormat theFormat = new DecimalFormat("#.######E0");
        StringBuffer theBuff;
		
		// check for pathology
		if (Double.isNaN(impulseOutput[0]))
		{
			theBuff = new StringBuffer("Impulse response not finite.");
			return theBuff;
		}
		
		// gather table data
        theBuff = new StringBuffer("Time (sec)\tImpulse Response\tStep Function\n");
		final double sampTime = 2. * Math.PI / theFreqs[0] / 512.;
        int index;
        for (index = 0; index < impulseOutput.length; index++)
        {
			theBuff.append(theFormat.format(index * sampTime));
			theBuff.append('\t');
            theBuff.append(theFormat.format(impulseOutput[index]));
            theBuff.append('\t');
            theBuff.append(theFormat.format(stepFcnOutput[index]));
            theBuff.append('\n');
        }
        return theBuff;
    }
        
    // draw Bode plot in first tabbed pane
    void paintPlot(Graphics g)
    {
        final boolean hidePhase = true;   // only gain is shown
        
        // move origin to make room for text labels
        g.translate(50, 3);
        
        // draw white rectangle for plot area
        g.setColor(Color.white);
        g.fillRect(0, 0, 599, 299);
        
        // draw log frequency scale
        final DecimalFormat theFormat = new DecimalFormat("#.####");
        double aFreq;
        int index;
        int outer;
        int inner = 0;
        for (outer = 1; outer < 10; outer++)
        {
            for (inner = 0 ; inner < numDecades; inner++)
            {   
                // draw vertical grid lines
                int gridx = (int) (Math.log(outer) * theRange / Math.log(10.0) + 0.5 + inner * theRange);
                aFreq = outer * startFreq * Math.pow(10.,inner);
                g.setColor(Color.lightGray);
                g.drawLine(gridx, 0, gridx, 299);
                g.setColor(Color.black);
                
                // draw text labels as needed
                switch (numDecades)
                {
                    // handle 4 decades plot
                case 4:
                    switch (outer)
                    {
                    case 1:
                    case 3:
                        g.drawLine(gridx, 299, gridx, 304);
                        g.drawString(theFormat.format(aFreq), gridx, 317);
                        break;
                    default:
                        break;
                    }
                    break;
                        
                    // handle 3 decades plot
                case 3:
                    switch (outer)
                    {
                    case 1:
                    case 2:
                    case 5:
                        g.drawLine(gridx, 299, gridx, 304);
                        g.drawString(theFormat.format(aFreq), gridx, 317);
                        break;
                    default:
                        break;
                    }
                    break;
                            
                    // handle 2 decades plot
                case 2:
                    switch (outer)
                    {
                    case 1:
                    case 2:
                    case 4:
                    case 6:
                        g.drawLine(gridx, 299, gridx, 304);
                        g.drawString(theFormat.format(aFreq), gridx, 317);
                        break;
                    default:
                        break;
                    }
                    break;
                          
                    // should never reach here
                default:
                    break;
                }
            }
        }
        
        // special case for last label on the right
        g.drawLine(599, 299, 599, 304);
        aFreq = startFreq * Math.pow(10.,inner);
        g.drawString(theFormat.format(aFreq), 599, 317);
        
        // check that data exists before plotting magnitude
        if ((null == theResult) || (0 == theResult.length))
        {
            System.out.println("Error: nothing to plot.");
            return;
        }

        // convert all data points to dB and find the vertical extremes
        double[] dBResult = new double[theResult.length];
        double maxDB = -1.e10;
        double minDB =  1.e10;
        for (index = 0; index < theResult.length; index++)
        {
            double theMag = theResult[index].mod();
            double theDB;
            if (theMag > 0.0)
            {theDB = 20.0 * Math.log(theMag) / Math.log(10.0);}
            else
            {theDB = -120.0;}
            dBResult[index] = theDB;
            maxDB = Math.max(maxDB, theDB);
            minDB = Math.min(minDB, theDB);
        }

        // fit the whole curve in the window, rounded to a multiple of 6 dB
        maxDB = 6.0 * Math.ceil((maxDB + 1.0)/6.0);
        minDB = 6.0 * Math.floor((minDB - 1.0)/6.0);
        if ((maxDB - minDB) < 12.0) {maxDB = minDB + 12.0;}

        // use a wider label step when the vertical span is large
        double span = maxDB - minDB;
        double step = 6.0;
        if (span > 96.0) {step = 24.0;}
        else if (span > 48.0) {step = 12.0;}
        final double pixelsPerDB = 300.0 / span;

        // draw linear dB scale and horizontal grid lines
        double level;
        for (level = minDB; level <= maxDB + 0.01; level += step)
        {
            int gridy = (int)((maxDB - level) * pixelsPerDB + 0.5);
            g.setColor(Color.lightGray);
            g.drawLine(0, gridy, 599, gridy);
            g.setColor(Color.black);
            g.drawString(String.valueOf((int)Math.round(level)), -35, gridy + 4);
        }

        // draw legend
        g.setColor(Color.black);
        if (unitsHz) {g.drawString("Freq.  (Hz)", 267, 290);}
        else {g.drawString("Freq.  (rad/sec)", 267, 290);}
        g.setColor(Color.blue);
        g.drawString("Gain (dB)", 10, 18);

        // draw outline rectangle on top of everything
        g.setColor(Color.black);
        g.drawRect(0, 0, 599, 299);

        // reduce clip area while plotting
        g.clipRect(1, 1, 599, 299);

        // plot the magnitude response (the only curve shown)
        int oldy = 0;
        int newy = 0;
        int oldx = 0;
        g.setColor(Color.blue);
        for (index = 0; index < theResult.length; index++)
        {
            newy = (int)((maxDB - dBResult[index]) * pixelsPerDB + 0.5);
            if (0 == index){oldy = newy;}
            else {g.drawLine(oldx, oldy, (int)(index), newy);}
            oldy = newy;
            oldx = index;
        }
    }
    
    // draw Nyquist plot in second tabbed pane
    void paintPolar(Graphics g)
    {
        final boolean hidePhase = true;   // only gain is shown

        // move origin to make room for text labels
        g.translate(40, 3);
        
        // scale plot to fit width and height
        double xfactor = Math.max(maxReal, -minReal);
        double yfactor = Math.max(maxImag, -minImag);
        double preFactor = Math.max(0.5 * xfactor, yfactor);
        preFactor = Math.max(1.e-6, preFactor);
        
        // find a 'nice' number to set scale factor
        double mult = Math.log(preFactor) / Math.log(10.);
        mult = Math.pow(10., Math.round(mult - 1.5));
        preFactor = mult * Math.round(preFactor / mult);
        final int scale = 13;
        double factor = 10. * scale / preFactor;
        
        // draw white rectangle for plot area
        g.setColor(Color.white);
        g.fillRect(0, 0, 599, 299);
        
        // draw horiz and vert axes
        g.setColor(Color.lightGray);
        g.drawLine(0, 150, 604, 150);
        g.drawLine(300, 0, 300, 304);
    
        // draw ticks and grid lines for vertical axis
        final DecimalFormat theFormat = new DecimalFormat("#.######");
        int index;
        for (index = -10; index <= 10; index++)
        {
            if (0 == index % 10)
            {
                g.setColor(Color.gray);
                g.drawLine(294,150+index*scale,306,150+index*scale);
                g.setColor(Color.black);
                g.drawLine(600,150+index*scale,604,150+index*scale);
                String theStr = theFormat.format(index*preFactor/10.);
                g.drawString(theStr, 610, 154-index*scale);
            }
            else if (0 == index % 5)
            {
                g.setColor(Color.gray);
                g.drawLine(296,150+index*scale,304,150+index*scale);
                g.drawLine(600,150+index*scale,604,150+index*scale);
            }
            else
            {
                g.setColor(Color.lightGray);
                g.drawLine(298,150+index*scale,302,150+index*scale);
            }
        }
        
        // draw ticks and grid lines for horizontal axis
        for (index = -21; index <= 21; index++)
        {
            g.setColor(Color.lightGray);
            if (0 == index % 10)
            {
                g.setColor(Color.gray);
                g.drawLine(300+index*scale,144,300+index*scale,156);
                g.setColor(Color.black);
                g.drawLine(300+index*scale,300,300+index*scale,304);
                String theStr = theFormat.format(index*preFactor/10.);
                g.drawString(theStr, 300+index*scale, 317);
            }
            else if (0 == index % 5)
            {
                g.setColor(Color.gray);
                g.drawLine(300+index*scale,146,300+index*scale,154);
            }
            else
            {
                g.setColor(Color.lightGray);
                g.drawLine(300+index*scale,148,300+index*scale,152);
            }
        }
        
        // draw outline rectangle on top
        g.setColor(Color.black);
        g.drawRect(0, 0, 599, 299);
        g.drawString("Imaginary Plane", 256, 15);

        // if data exists, plot magnitude
        if ((theResult == null) || (theResult.length == 0))
        {
            System.out.println("Error: nothing to plot.");
            return;
        }

        // reduce clip area while plotting
        g.clipRect(1, 1, 598, 298);

        // draw text label for first point
        int newx = 0;
        int newy = 0;
        int oldx = 0;
        int oldy = 0;
                        
        // plot negative frequencies if enabled
        if (!hidePhase)
        {
            // draw unit circle
            int tickx = (int)(300.5 - factor);
            int dia = (int)(2. * factor);
            g.setColor(Color.lightGray);
            g.drawOval(tickx, tickx-150, dia, dia);
            
            // plot response
            g.setColor(Color.magenta);
            for (index = 0; index < theResult.length; index++)
            {
                newx = (int)(300.5 + factor * theResult[index].real());
                newy = (int)(150.5 + factor * theResult[index].imag());
                if (0 == index)
                {   // draw tick mark at -1
                    oldx = newx;
                    oldy = newy;
                    g.drawLine(tickx, 142, tickx, 158);
                }
                else {g.drawLine(oldx, oldy, newx, newy);}
                oldx = newx;
                oldy = newy;
            }
        }

        // plot continuous curve
        g.setColor(Color.black);
        for (index = 0; index < theResult.length; index++)
        {
            newx = (int)(300.5 + factor * theResult[index].real());
            newy = (int)(150.5 - factor * theResult[index].imag());
            if (0 == index)
            {   // special handling for first point, text label
                oldx = newx;
                oldy = newy;
                g.drawString("\u03B1", newx-12, newy-3);
                g.setColor(Color.blue);
            }
            else {g.drawLine(oldx, oldy, newx, newy);}
            oldx = newx;
            oldy = newy;
        }

        // draw text label for last point
        g.setColor(Color.black);
        g.drawString("\u03C9", newx+3, newy-3);
    }
    
    void paintImpulse(Graphics g)
    {
        final boolean hidePhase = true;   // only gain is shown
        
        // move origin to make room for text labels
        g.translate(40, 3);
        
        // scale plot to fit width and height
        double maxResp = maxImpulse;
        double minResp = minImpulse;
        if (!hidePhase)
        {
            maxResp = Math.max(maxImpulse, maxStepFcn);
            minResp = Math.min(minImpulse, minStepFcn);
        }
        double yFactor = Math.max(maxResp, -minResp);
        double preFactor = Math.max(1.e-6, yFactor);
        
        // find a 'nice' number to set scale factor
        double mult = Math.log(preFactor) / Math.log(10.);
        mult = Math.pow(10., Math.round(mult - 1.5));
        preFactor = mult * Math.round(preFactor / mult);
        final int scale = 12;
        double factor = 10. * scale / preFactor;
        
        // draw white rectangle for plot area
        g.setColor(Color.white);
        g.fillRect(0, 0, 599, 299);
        
        // draw ticks and ticks and labels for horizontal axis
        final DecimalFormat theFormat = new DecimalFormat("#.####");
		final double sampTime = 2. * Math.PI / theFreqs[0] / 512.;
		g.setColor(Color.black);
        int index;
        for (index = 0; index < 501; index += 100)
        {
            g.drawLine(index+30, 299, index+30, 304);
            String theStr = theFormat.format(index * sampTime);
            g.drawString(theStr, index+34, 317);
        }
        
        // draw ticks and labels for vertical axis
        for (index = -10; index <= 10; index += 5)
        {
            if (0 == index % 10)
            {
                g.setColor(Color.black);
                g.drawLine(600,150+index*scale,604,150+index*scale);
                String theStr = theFormat.format(index*preFactor/10.);
                g.drawString(theStr, 610, 154-index*scale);
            }
        }
        
        // draw cross marks at grid points
        g.setColor(Color.lightGray);
        int outer, inner;
        for (outer = 30; outer < 600; outer += 100)
        {
            for (inner = -10; inner <= 10; inner += 5)
            {
                g.drawLine(outer-3,150+inner*scale,outer+3,150+inner*scale);
                g.drawLine(outer,150+inner*scale-3,outer,150+inner*scale+3);
            }
        }
        
        // draw grid lines through origin
        g.setColor(Color.lightGray);
        g.drawLine(30,0,30,299);
        g.drawLine(0,150,599,150);
        
        // draw outline rectangle and text legend
        g.setColor(Color.black);
        g.drawRect(0, 0, 599, 299);
		g.drawString("Time (sec)", 250, 290);
        g.setColor(Color.blue);
        g.drawString("Impulse Response", 10, 18);
        if (!hidePhase)
        {
            g.setColor(Color.magenta);
            g.drawString("Step Function", 500, 18);
        }
        
        // done if no data
        if ((null == impulseOutput) || (0 == impulseOutput.length))
        {
            System.out.println("Error: no impulse response to plot.");
            return;
        }
        else if ((null == stepFcnOutput) || (0 == stepFcnOutput.length))
        {
            System.out.println("Error: no step function to plot.");
            return;
        }
        
        // reduce clip area while plotting
        g.clipRect(1, 1, 598, 298);
        int oldx = 0;
        int oldy = 150;
        int newx = 30;
        int newy = 150;
        g.setColor(Color.blue);
        g.drawLine(oldx, oldy, newx, newy);
        oldx = newx;
        oldy = newy;
        for (index = 0; index < impulseOutput.length; index++)
        {
            // plot impulse response
            newx = (int)index + 32;
            newy = (int)(150.5 - factor*impulseOutput[index]);
            g.drawLine(oldx, oldy, newx, newy);
            oldx = newx;
            oldy = newy;
        }
        oldx = 0;
        oldy = 150;
        newx = 30;
        newy = 150;
        if (!hidePhase)
        {
            // plot step function response
            g.setColor(Color.magenta);
            g.drawLine(oldx, oldy, newx, newy);
            oldx = newx;
            oldy = newy;
            for (index = 0; index < stepFcnOutput.length; index++)
            {
                newx = (int)index + 32;
                newy = (int)(150.5 - factor*stepFcnOutput[index]);
                g.drawLine(oldx, oldy, newx, newy);
                oldx = newx;
                oldy = newy;
            }
        }
    }

    // calculate the complex reponses to all frequencies in input list
    private void computePlot(double[] nums, double[] dens)
    {
        // initialize extremes
        maxReal = -1.e10;
        minReal =  1.e10;
        maxImag = -1.e10;
        minImag =  1.e10;
        
        // check for empty arrays
        theResult = null;
        if (0 == nums.length){return;}
        if (0 == dens.length){return;}
        if (0 == theFreqs.length){return;}
		if (0. == theFreqs[0]){return;}
        
        // allocate memory for result array
        theResult = new Complex[theFreqs.length];
        
        // loop through frequencies in sequence
        int outer;
        for (outer = 0; outer < theFreqs.length; outer++)
        {
            // create complex representation of frequency
            Complex cFreq = new Complex(0, theFreqs[outer]);
            
            // initialize multiplier to unity
            Complex cMult = new Complex(1, 0);
            
            // calculate complex numerator using all coefficients
            Complex cNum = new Complex(0, 0);
            int inner;
            for (inner = 0; inner < nums.length; inner++)
            {
                // get next numerator coefficient
                Complex cCoef = new Complex(nums[inner], 0);
                
                // multiply complex frequency, add to result
                cCoef.mpy(cMult);
                cNum.add(cCoef);
                
                // increase order of complex frequency
                cMult.mpy(cFreq);
            }
            
            // reset multiplier to unity
            cMult = new Complex(1, 0);
            
            // calculate complex denominator using all coefficients
            Complex cDen = new Complex(0, 0);
            for (inner = 0; inner < dens.length; inner++)
            {
                // get next denominator coefficient
                Complex cCoef = new Complex(dens[inner], 0);
                
                // multiply complex frequency, add to result
                cCoef.mpy(cMult);
                cDen.add(cCoef);
                
                // increase order of complex frequency
                cMult.mpy(cFreq);
            }
            
            // divide numerator by denominator
            theResult[outer] = cNum.div(cDen);
            
            // check for extreme values at each frequency
            double realVal = theResult[outer].real();
            double imagVal = theResult[outer].imag();
            maxReal = Math.max(maxReal, realVal);
            minReal = Math.min(minReal, realVal);
            maxImag = Math.max(maxImag, imagVal);
            minImag = Math.min(minImag, imagVal);
        }
    }
    
    private void computeImpulse(double[] nums, double[] dens)
    {
        // initialize extremes
        maxImpulse = -1.e10;
        minImpulse =  1.e10;
        maxStepFcn = -1.e10;
        minStepFcn =  1.e10;
        
        // instantiate output arrays
        impulseOutput = new double[512];
        stepFcnOutput = new double[512];
		final double firstFreq = theFreqs[0];
        
        // check for empty arrays
        if (0 == nums.length) {return;}
        if (0 == dens.length) {return;}
        if (0 == firstFreq) {return;}
        
        // loop through frequencies in sequence
        int harmonic, iter;
        for (harmonic = -256; harmonic < 256; harmonic++)
        {
            // create complex representation of frequency
            Complex cFreq = new Complex(0, firstFreq * harmonic);
            
            // initialize multiplier to unity
            Complex cMult = new Complex(1, 0);
            
            // calculate complex numerator using all coefficients
            Complex cNum = new Complex(0, 0);
            for (iter = 0; iter < nums.length; iter++)
            {
                // get next numerator coefficient
                Complex cCoef = new Complex(nums[iter], 0);
                
                // multiply complex frequency, add to result
                cCoef.mpy(cMult);
                cNum.add(cCoef);
                
                // increase order of complex frequency
                cMult.mpy(cFreq);
            }
            
            // reset multiplier to unity
            cMult = new Complex(1, 0);
            
            // calculate complex denominator using all coefficients
            Complex cDen = new Complex(0, 0);
            for (iter = 0; iter < dens.length; iter++)
            {
                // get next denominator coefficient
                Complex cCoef = new Complex(dens[iter], 0);
                
                // multiply complex frequency, add to result
                cCoef.mpy(cMult);
                cDen.add(cCoef);
                
                // increase order of complex frequency
                cMult.mpy(cFreq);
            }
            
            // divide numerator by denominator
            Complex xferFcn = cNum.div(cDen);
            
            // sum up output for each harmonic
            for (iter = 0; iter < 512; iter++)
            {
                Complex cPhase = new Complex(0, iter * harmonic / 512. * 2. * Math.PI);
                Complex.exp(cPhase);
                Complex cResp = cPhase.mpy(xferFcn);
                impulseOutput[iter] += cResp.real()/512.;
            }
        }
        
        // integrate to obtain step function response
        stepFcnOutput[0] = impulseOutput[0];
        for (iter = 1; iter < stepFcnOutput.length; iter++)
        {
            stepFcnOutput[iter] = impulseOutput[iter] + stepFcnOutput[iter-1];
        }
        
        // update max and min values
        for (iter =0; iter < 500; iter++)
        {
            maxImpulse = Math.max(maxImpulse, impulseOutput[iter]);
            minImpulse = Math.min(minImpulse, impulseOutput[iter]);
            maxStepFcn = Math.max(maxStepFcn, stepFcnOutput[iter]);
            minStepFcn = Math.min(minStepFcn, stepFcnOutput[iter]);
        }
    }
}

//==========================================================\\
// complex values for transfer functions
class Complex
{
    // real part of number
    private double x;

    // imaginary part of number
    private double y;

    // default constructor
    Complex()
    {
        x = 0.0;    // initialize real component
        y = 0.0;    // initialize imaginary component
    }

    // constructor with arguments
    Complex(double r, double i)
    {
        x = r;    // set real component
        y = i;    // set imaginary component
    }

    // return real part of complex number
    double real(){return x;}

    // return imaginary part of complex number
    double imag(){return y;}

    // return the modulus (magnitude) of complex number
    double mod(){return Math.sqrt(x * x + y * y);}

    // return the argument (phase angle in radians) of complex number
    double arg(){return Math.atan2(y, x);}

    // add c to this, return this
    Complex add(Complex c)
    {
        x += c.x;
        y += c.y;
        return this;
    }

    // multiply this by c, return this
    Complex mpy(Complex c)
    {
        double x_new = x*c.x - y*c.y;
        double y_new = x*c.y + y*c.x;

        // move result to this
        x = x_new; y = y_new;
        return this;
    }

    // divide this by c, return this
    Complex div(Complex c)
    {
        // rationalize to make denominator real
        double den = c.x*c.x + c.y*c.y;

        // apply result
        double x_new = (x*c.x + y*c.y)/den;
        double y_new = (c.x*y - c.y*x)/den;

        // move result to this
        x = x_new; y = y_new;
        return this;
    }

    // take exponential of c, return c
    static Complex exp(Complex c)
    {
        double x_new = Math.exp(c.x) * Math.cos(c.y);
        double y_new = Math.exp(c.x) * Math.sin(c.y);
        
        // move result to this
        c.x = x_new; c.y = y_new;
        return c;
    }
    
    // obtain string representation of complex number
    // designed to be compatible with MS Excel
    public String toString()
    {
        // use scientific notation to 6 sig. figs.
        final DecimalFormat theFormat = new DecimalFormat("+#.######E0;-#");
        String result = new String(theFormat.format(x)
            + theFormat.format(y) + "i");
        return result;
    }
}

//==========================================================\\
// this class holds only static methods, no instance data
class Polynomial
{
    // convert list of coefficients from input string
    // to an array of doubles
    static double[] convertPoly(String theStr)
    {
        // obtain numerator coefficients from text field
        theStr = theStr.replace(',', ' ');
        theStr = theStr.trim();
        StringTokenizer theToken = new StringTokenizer(theStr);
        double[] theCoeff = new double[theToken.countTokens()];

        // load coefficients into array in reverse order
        int index;
        for (index = theCoeff.length - 1; index >= 0 ; index--)
        {
            theCoeff[index] = Double.parseDouble(theToken.nextToken());
        }
        return theCoeff;
    }

    // convert list of polynomials from input string
    // to an array of doubles
    static double[] convertPolyList(String theStr)
    {
        // initialize return value to unity
        double[] theReply = {1};

        // polynomials separated by ']' characters
        theStr = theStr.replace('(', ' ');
        theStr = theStr.replace('[', ' ');
        theStr = theStr.replace(')', ';');
        theStr = theStr.replace(']', ';');
        theStr = theStr.trim();
        StringTokenizer theToken = new StringTokenizer(theStr, ";");
        int index;
        for (index =  0; theToken.countTokens() > 0; index++)
        {
            double[] theArray = convertPoly(theToken.nextToken());
            theReply = multiply(theReply, theArray);
        }
        return theReply;
    }

    static double[] multiply(double[] array1, double[] array2)
    {
        double[] theReply = new double[array1.length + array2.length - 1];
        int outer;
        for (outer = 0; outer < array1.length; outer++)
        {
            int inner;
            for (inner = 0; inner < array2.length; inner++)
            {
                theReply[outer + inner] += (array1[outer] * array2[inner]);
            }
        }
        return theReply;
    }

    static void showArray(double[] theArray)
    {
        int index;
        boolean first = true;
        final DecimalFormat theFormat = new DecimalFormat("#.######");
        for (index = (theArray.length-1); index >= 0; index--)
        {
            if (!first){System.out.print(", ");}
            System.out.print(theFormat.format(theArray[index]));
            first = false;
        }
        System.out.println();
    }
}
