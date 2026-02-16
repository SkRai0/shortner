package cto.shortly.shortner.exception;

public class ExpiredLinkException extends RuntimeException {
	public ExpiredLinkException(String alias) {
		super("Link has expired: " + alias);
	}
}
