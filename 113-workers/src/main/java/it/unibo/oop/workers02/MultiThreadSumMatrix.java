package it.unibo.oop.workers02;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of the class that calculate sum of matrix with thread.
 * MultiThreadSumMatrix
 */

public class MultiThreadSumMatrix implements SumMatrix {

    private final int nThread;

    /**
     * Constructor.
     * @param nThread
     */

    public MultiThreadSumMatrix(final int nThread) {
        this.nThread = nThread;
    }

    @Override
    public double sum(final double[][] matrix) {
        int dimension = 0;
        for (int numLines = 0 ; numLines < matrix.length ; numLines++) {
            dimension += matrix[numLines].length;
        }
        final int size = (dimension + this.nThread - 1) / this.nThread;

        final List<Worker> workers = new ArrayList<>(this.nThread);
        for (int start = 0; start < dimension; start += size) {
            final int count = Math.min(size, dimension - start);
            workers.add(new Worker(matrix, start, count));
        }
        for (final Worker w: workers) {
            w.start();
        }
        double sum = 0;
        for (final Worker worker: workers) {
            try {
                worker.join();
                sum += worker.getResult();
            } catch (final InterruptedException e) {
                throw new IllegalStateException(e);
            }
        }
        return sum;
    }

        private static class Worker implements Runnable {
        private final double[][] matrix;
        private final int startpos;
        private final int nelem;
        private final Thread thread;
        private double res;

        /**
         * Build a new worker.
         *
         * @param matrix
         *            the matrix to sum
         * @param startpos
         *            the initial position for this worker
         * @param nelem
         *            the no. of elems to sum up for this worker
         */
        Worker(final double[][] matrix, final int startpos, final int nelem) {
            this.matrix = matrix;
            this.startpos = startpos;
            this.nelem = nelem;
            this.thread = new Thread(this);
        }

        void start() {
            thread.start();
        }

        void join() throws InterruptedException {
            thread.join();
        }

        @Override
        public synchronized void run() {
            // Println used to show the working ranges for debugging purposes
            int remaining = this.startpos;
            int startNumLine = 0;
            while (startNumLine < this.matrix.length && remaining >= this.matrix[startNumLine].length) {
                remaining -= this.matrix[startNumLine].length;
                startNumLine++;
            }
            final int startNumColumn = remaining;
            final int lastIndex = Math.max(this.startpos, this.startpos + this.nelem - 1);
            int endRem = lastIndex;
            int finishNumLine = 0;
            while (finishNumLine < this.matrix.length - 1 && endRem >= this.matrix[finishNumLine].length) {
                endRem -= this.matrix[finishNumLine].length;
                finishNumLine++;
            }
            final int finishNumColumn = endRem;
            IO.println("Working from position [" + startNumLine +"][" + startNumColumn + "] to position [" + finishNumLine + "][" + finishNumColumn + "]");
            int counter = 0;
            int i = startNumLine;
            int j = startNumColumn;
            while (counter < this.nelem && i < this.matrix.length) {
                if (j == this.matrix[i].length) {
                    i++;
                    j = 0;
                    if (i >= this.matrix.length) {
                        break;
                    }
                }
                this.res += this.matrix[i][j];
                counter++;
                j++;
            }
        }

        /**
         * Returns the result of summing up the integers within the list.
         *
         * @return the sum of every element in the array
         */
        synchronized double getResult() {
            return this.res;
        }
        
    }
}
