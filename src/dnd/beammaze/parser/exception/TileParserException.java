package dnd.beammaze.parser.exception;

public class TileParserException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 5870186694029831184L;

	public TileParserException() {
	}

	public TileParserException(String message) {
		super(message);
	}

	public TileParserException(Throwable cause) {
		super(cause);
	}

	public TileParserException(String message, Throwable cause) {
		super(message, cause);
	}

	public TileParserException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

}
