package it.unibo.oop.reactivegui03;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import it.unibo.oop.JFrameUtil;

import java.io.Serial;

/**
 * Second example of reactive GUI.
 */

public final class AnotherConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;
    private final JLabel display = new JLabel("0");
    private final JButton up = new JButton("up");
    private final JButton down = new JButton("down");
    private final JButton stop = new JButton("stop");
    private final transient MyAgent agent = new MyAgent();

    /**
     * Constructor to create the CGUI.
     */

    public AnotherConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel canvas = new JPanel();
        this.getContentPane().add(canvas);
        canvas.add(display);
        canvas.add(this.up);
        canvas.add(this.down);
        canvas.add(this.stop);
        this.setVisible(true);
        this.up.addActionListener(e -> this.agent.goUp());
        this.down.addActionListener(e -> this.agent.goDown());
        this.stop.addActionListener(e -> {
            this.agent.stopCounting();
            this.agent.stopCounting();
            this.stop.setEnabled(false);
            this.up.setEnabled(false);
            this.down.setEnabled(false);
        });
        final Thread thread1 = new Thread(this.agent);
        thread1.start();
        final MySecondAgent agent2 = new MySecondAgent();
        final Thread thread2 = new Thread(agent2);
        thread2.start();
        try {
            thread1.join();
            thread2.join();
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Method to disabled all buttons.
     */
    private void stopAll() {
        this.agent.stopCounting();
        SwingUtilities.invokeLater(() -> {
            this.up.setEnabled(false);
            this.down.setEnabled(false);
            this.stop.setEnabled(false);
        });
    }

    /**
     * Creation of the nested class for all button.
     * MyAgent
     */
    final class MyAgent implements Runnable {

        private volatile boolean stop;
        private int counter;
        private volatile int decision;

        @Override
        public void run() {
            while (!this.stop) {
                try {
                    if (this.decision == 1) {
                        this.counter--;
                    } else if (this.decision == 2) {
                        this.counter++;
                    }
                    Thread.sleep(100);
                    SwingUtilities.invokeLater(() -> AnotherConcurrentGUI.this.display.setText(Integer.toString(this.counter)));
                } catch (final InterruptedException e) {
                    IO.println("ERROR");
                }
            }
        }

        synchronized void goUp() {
            this.setFalse();
            this.decision = 2;
        }

        synchronized void goDown() {
            this.setFalse();
            this.decision = 1;
        }

        synchronized void stopCounting() {
            this.stop = true;
        }

        private void setFalse() {
            this.stop = false;
        }

        boolean isStopped() {
            return this.stop;
        }
    }

    /**
     * Creation of the second agent for the second thread.
     * MySecondAgent
     */
    private final class MySecondAgent implements Runnable {

        private static final long TIME = 10_000L;

        @Override
        public void run() {
            try {
                Thread.sleep(TIME);
                if (!AnotherConcurrentGUI.this.agent.isStopped()) {
                    AnotherConcurrentGUI.this.stopAll();
                }
            } catch (final InterruptedException e) {
                IO.println("ERROR");
            }
        }
    }
}
