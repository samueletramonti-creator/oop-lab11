package it.unibo.oop.reactivegui02;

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

public final class ConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;
    private final JLabel display = new JLabel("0");

    /**
     * Constructor to create the CGUI.
     */

    public ConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel canvas = new JPanel();
        this.getContentPane().add(canvas);
        canvas.add(display);
        final JButton up = new JButton("up");
        canvas.add(up);
        final JButton down = new JButton("down");
        canvas.add(down);
        final JButton stop = new JButton("stop");
        canvas.add(stop);
        this.setVisible(true);
        final MyAgent agent = new MyAgent();
        up.addActionListener(e -> agent.goUp());
        down.addActionListener(e -> agent.goDown());
        stop.addActionListener(e -> {
            agent.stopCounting();
            agent.stopCounting();
            stop.setEnabled(false);
            up.setEnabled(false);
            down.setEnabled(false);
        });
        new Thread(agent).start();
    }

    /**
     * Creation of the nested class for all button.
     * MyAgent
     */
    private final class MyAgent implements Runnable {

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
                    SwingUtilities.invokeLater(() -> ConcurrentGUI.this.display.setText(Integer.toString(this.counter)));
                } catch (final InterruptedException e) {
                    IO.println("ERROR");
                }
            }
        }

        void goUp() {
            this.setFalse();
            this.decision = 2;
        }

        void goDown() {
            this.setFalse();
            this.decision = 1;
        }

        void stopCounting() {
            this.stop = true;
        }

        void setFalse() {
            this.stop = false;
        }
    }
}
