package za.net.naturalapps1000.retrocalc;

import java.util.ArrayList;
import java.util.List;
import java.time.Duration;
import java.time.format.DateTimeParseException;
import javafx.scene.input.MouseEvent;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class PrimaryController {

    // Top combined display removed from FXML; segments display time
    @FXML
    private Label displayLabel;
    @FXML
    private Label hoursLabel;
    @FXML
    private Label minutesLabel;
    @FXML
    private Label secondsLabel;
    @FXML
    private Button backspaceButton;
    private enum Segment { HOUR, MINUTE, SECOND }
    private Segment selectedSegment = Segment.HOUR;
    private String[] segmentBuffers = new String[]{"00","00","00"};

    private StringBuilder currentInput = new StringBuilder();
    private List<String> operandsAndOperators = new ArrayList<>();
    private boolean inErrorState = false;
    private boolean startNewInput = true;
    private String lastEquation = null;

    @FXML
    private void initialize() {
        resetCalculator();
    }

    /**
     * Appends digits and the colon to the current input string.
     */
    @FXML
    private void handleDigitAction(ActionEvent event) {
        if (inErrorState) return;
        String value = ((Button) event.getSource()).getText();
        lastEquation = null; // Clear previous result equation when typing starts
        if (startNewInput) {
            segmentBuffers = new String[]{"","",""};
            startNewInput = false;
        }

        int idx = selectedSegment == Segment.HOUR ? 0 : (selectedSegment == Segment.MINUTE ? 1 : 2);
        String buf = segmentBuffers[idx] == null ? "" : segmentBuffers[idx];
        int maxLen = 6;
        if (buf.length() >= maxLen) {
            inErrorState = true;
            if (displayLabel != null) displayLabel.setText("Error");
            return;
        }
        segmentBuffers[idx] = buf + value;
        updateCombinedDisplay();
    }

    /**
     * Handles operator clicks (+, -).
     */
    @FXML
    private void handleOperatorAction(ActionEvent event) {
        if (inErrorState) return;
        String newOp = ((Button) event.getSource()).getText();

        if (startNewInput) {
            // If we are waiting for input but user clicks operator, check if we should swap the last operator
            if (!operandsAndOperators.isEmpty()) {
                int lastIdx = operandsAndOperators.size() - 1;
                if (isOperator(operandsAndOperators.get(lastIdx))) {
                    operandsAndOperators.set(lastIdx, newOp);
                    selectedSegment = Segment.HOUR;
                    refreshSegmentHighlight();
                    updateDisplay();
                    return;
                }
            }
            // If list is empty (fresh start or after equals), treat current input as first operand
            operandsAndOperators.add(currentInput.toString());
            operandsAndOperators.add(newOp);
        } else {
            // User finished typing a number
            operandsAndOperators.add(currentInput.toString());
            operandsAndOperators.add(newOp);
        }
        lastEquation = null;
        startNewInput = true;
        selectedSegment = Segment.HOUR;
        refreshSegmentHighlight();
        segmentBuffers = new String[]{"00","00","00"};
        updateCombinedDisplay();
    }

    /**
     * Clears the current state of the calculator.
     */
    @FXML
    private void handleClearAction() {
        resetCalculator();
    }

    /**
     * Clears the last entered number (Clear Entry).
     */
    @FXML
    private void handleBackspaceAction(ActionEvent event) {
        if (inErrorState) return;
        segmentBuffers = new String[]{"","",""};
        currentInput.setLength(0);
        updateCombinedDisplay();
    }

    /**
     * Performs the calculation when the '=' button is pressed.
     */
    @FXML
    private void handleEqualsAction() {
        if (inErrorState) return;

        // If user presses equals without typing a new number, we can ignore or handle repeat.
        // Standard behavior: if waiting for input, maybe just use current total?
        // For now, let's assume we need a final operand if the list ends in an operator.
        if (!startNewInput) {
            operandsAndOperators.add(currentInput.toString());
        }

        try {
            if (operandsAndOperators.isEmpty()) return;

            String resultString = calculateCurrentTotal();

            // Store the full equation for display
            lastEquation = String.join(" ", operandsAndOperators) + " = " + resultString;
            operandsAndOperators.clear();
            startNewInput = true;
            
            // Populate segment buffers with the result so it can be used for the next operation
            int[] parts = parseHMS(resultString);
            segmentBuffers = new String[]{String.valueOf(parts[0]), String.valueOf(parts[1]), String.valueOf(parts[2])};
            
            selectedSegment = Segment.HOUR;
            refreshSegmentHighlight();
            updateCombinedDisplay();

        } catch (DateTimeParseException e) {
            // show zeros on error
            segmentBuffers = new String[]{"00","00","00"};
            updateCombinedDisplay();
            inErrorState = true;
        }
    }

    private String calculateCurrentTotal() {
        if (operandsAndOperators.isEmpty()) return currentInput.toString();
        
        // Simple left-to-right evaluation
        String acc = operandsAndOperators.get(0);
        for (int i = 1; i < operandsAndOperators.size(); i += 2) {
            String op = operandsAndOperators.get(i);
            if (i + 1 < operandsAndOperators.size()) {
                String nextVal = operandsAndOperators.get(i + 1);
                acc = performOperation(acc, nextVal, op);
            }
        }
        return acc;
    }

    private String performOperation(String op1, String op2, String operator) {
        Duration duration1 = parseToDuration(op1);
        Duration duration2 = parseToDuration(op2);
        Duration resultDuration;

        switch (operator) {
            case "+":
                resultDuration = duration1.plus(duration2);
                break;
            case "-":
                resultDuration = duration1.minus(duration2);
                break;
            default:
                throw new IllegalStateException("Unexpected operator: " + operator);
        }

        long seconds = resultDuration.getSeconds();
        long absSeconds = Math.abs(seconds);
        String positiveOrNegative = seconds < 0 ? "-" : "";
        return String.format("%s%02d:%02d:%02d", positiveOrNegative, absSeconds / 3600, (absSeconds % 3600) / 60, absSeconds % 60);
    }

    private Duration parseToDuration(String s) {
        if (s == null || s.isEmpty()) return Duration.ZERO;
        boolean negative = s.startsWith("-");
        String absS = negative ? s.substring(1) : s;
        int[] parts = parseHMS(absS);
        return Duration.ofHours(parts[0]).plusMinutes(parts[1]).plusSeconds(parts[2]).multipliedBy(negative ? -1 : 1);
    }

    private void updateDisplay() {
        // show combined segments in the three labels
        String combined = currentInput.length() > 0 ? currentInput.toString() : combineSegments();
        try {
            int[] hms = parseHMS(combined);
            if (hoursLabel != null) hoursLabel.setText(String.format("%02d", Math.abs(hms[0])));
            if (minutesLabel != null) minutesLabel.setText(String.format("%02d", Math.abs(hms[1])));
            if (secondsLabel != null) secondsLabel.setText(String.format("%02d", Math.abs(hms[2])));

            // Update top display label with arithmetic context
            if (displayLabel != null) {
                if (lastEquation != null) {
                    displayLabel.setText(lastEquation);
                } else if (!operandsAndOperators.isEmpty()) {
                    displayLabel.setText(String.join(" ", operandsAndOperators) + (startNewInput ? "" : " " + combined));
                } else {
                    displayLabel.setText(combined);
                }
            }
        } catch (DateTimeParseException ex) {
            // best-effort split for partial input
            String[] parts = combined.split(":");
            try {
                if (hoursLabel != null) hoursLabel.setText(parts.length > 0 ? parts[0] : "00");
                if (minutesLabel != null) minutesLabel.setText(parts.length > 1 ? parts[1] : "00");
                if (secondsLabel != null) secondsLabel.setText(parts.length > 2 ? parts[2] : "00");
            } catch (Exception ignore) {}
        }
    }

    private void resetCalculator() {
        currentInput.setLength(0);
        operandsAndOperators.clear();
        inErrorState = false;
        startNewInput = true;
        lastEquation = null;
        segmentBuffers = new String[]{"00","00","00"};
        selectedSegment = Segment.HOUR;
        refreshSegmentHighlight();
        updateCombinedDisplay();
    }

    private int[] parseHMS(String s) throws DateTimeParseException {
        int h = 0, m = 0, sec = 0;
        if (s == null || s.isEmpty()) return new int[]{0,0,0};
        try {
            if (s.contains(":")) {
                String[] parts = s.split(":");
                if (parts.length > 0 && parts[0].length() > 0) h = Integer.parseInt(parts[0]);
                if (parts.length > 1 && parts[1].length() > 0) m = Integer.parseInt(parts[1]);
                if (parts.length > 2 && parts[2].length() > 0) sec = Integer.parseInt(parts[2]);
            } else {
                h = Integer.parseInt(s);
            }
        } catch (NumberFormatException e) {
            throw new DateTimeParseException("Invalid number in time", s, 0);
        }
        return new int[]{h, m, sec};
    }

    private String combineSegments() {
        String h = segmentBuffers[0] == null || segmentBuffers[0].isEmpty() ? "00" : String.format("%02d", Integer.parseInt(segmentBuffers[0]));
        String m = segmentBuffers[1] == null || segmentBuffers[1].isEmpty() ? "00" : String.format("%02d", Integer.parseInt(segmentBuffers[1]));
        String s = segmentBuffers[2] == null || segmentBuffers[2].isEmpty() ? "00" : String.format("%02d", Integer.parseInt(segmentBuffers[2]));
        return String.format("%s:%s:%s", h, m, s);
    }

    private void updateCombinedDisplay() {
        String combined = combineSegments();
        currentInput.setLength(0);
        currentInput.append(combined);
        updateDisplay();
    }

    public void handleSegmentClick(MouseEvent ev) {
        Object src = ev.getSource();
        if (src == hoursLabel) selectedSegment = Segment.HOUR;
        else if (src == minutesLabel) selectedSegment = Segment.MINUTE;
        else if (src == secondsLabel) selectedSegment = Segment.SECOND;
        refreshSegmentHighlight();
    }

    private void refreshSegmentHighlight() {
        String selStyle = "-fx-background-color: lightblue; -fx-border-color: #5a5a5a; -fx-border-width: 2; -fx-padding:8;";
        String normal = "-fx-border-color: lightgray; -fx-background-color: white; -fx-padding:8;";
        if (hoursLabel != null) hoursLabel.setStyle(selectedSegment == Segment.HOUR ? selStyle : normal);
        if (minutesLabel != null) minutesLabel.setStyle(selectedSegment == Segment.MINUTE ? selStyle : normal);
        if (secondsLabel != null) secondsLabel.setStyle(selectedSegment == Segment.SECOND ? selStyle : normal);
    }

    private boolean isOperator(String s) {
        return "+".equals(s) || "-".equals(s);
    }
}
