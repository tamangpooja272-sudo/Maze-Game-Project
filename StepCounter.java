/**
 * Counts successful player movements.
 */
public class StepCounter {
	private int steps;

	/**
	 * Gets the current step count.
	 *
	 * @return the number of steps
	 */
	public int getSteps() {
		return steps;
	}

	/**
	 * Increments the step count.
	 */
	public void increaseSteps() {
		steps++;
	}

	/**
	 * Resets the step count to zero.
	 */
	public void resetSteps() {
		steps = 0;
	}

	/**
	 * Creates a step counter starting at zero.
	 */
	public StepCounter() {
		steps = 0;
	}
}
