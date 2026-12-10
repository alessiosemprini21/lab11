package it.unibo.oop.reactivegui03;

import it.unibo.oop.JFrameUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public final class AnotherConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(AnotherConcurrentGUI.class);
    private final JLabel display = new JLabel("0");
    private final JButton stop = new JButton("stop");
    private final JButton up = new JButton("up");
    private final JButton down = new JButton("down");

    public AnotherConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel panel = new JPanel();
        panel.add(display);
        panel.add(up);
        panel.add(down);
        panel.add(stop);
        this.getContentPane().add(panel);
        this.setVisible(true);

        final Agent agent = new Agent();
        final TimeoutAgent timeoutAgent = new TimeoutAgent(agent);
        new Thread(agent).start();
        new Thread(timeoutAgent).start();

        stop.addActionListener(e -> agent.stopCounting());
        up.addActionListener(e -> agent.incrementUp = true);
        down.addActionListener(e -> agent.incrementUp = false);
    }

    private final class Agent implements Runnable {

        private volatile boolean stopAgent;
        private volatile boolean incrementUp = true;
        private static final long TIMEOUT_MILLIS = 100L;
        private int counter;

        @Override
        public void run() {
            while (!this.stopAgent) {
                try {
                    final var nextText = Integer.toString(this.counter);
                    SwingUtilities.invokeAndWait(() -> AnotherConcurrentGUI.this.display.setText(nextText));
                    if (incrementUp) {
                        this.counter++;
                    } else {
                        this.counter--;
                    }
                    Thread.sleep(TIMEOUT_MILLIS);
                } catch (InvocationTargetException | InterruptedException ex) {
                    LOGGER.error(ex.getMessage(), ex);
                }
            }
        }

        void stopCounting() {
            this.stopAgent = true;
            up.setEnabled(false);
            down.setEnabled(false);
            stop.setEnabled(false);
        }
    }

    private static final class TimeoutAgent implements Runnable {

        private final Agent agent;
        private static final long TIMEOUT_MILLIS = 10000L;

        TimeoutAgent(final Agent agent) {
            this.agent = agent;
        }

        @Override
        public void run() {
            try {
                Thread.sleep(TIMEOUT_MILLIS);
                SwingUtilities.invokeLater(agent::stopCounting);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }
}