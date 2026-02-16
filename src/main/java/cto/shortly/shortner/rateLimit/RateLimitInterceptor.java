package cto.shortly.shortner.rateLimit;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

	private final IpRateLimiterService ipRateLimiterService;

	public RateLimitInterceptor(IpRateLimiterService ipRateLimiterService) {
		this.ipRateLimiterService = ipRateLimiterService;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		if (!"POST".equalsIgnoreCase(request.getMethod())) {
			return true;
		}

		String ip = request.getRemoteAddr();
		if (ipRateLimiterService.allow(ip)) {
			return true;
		}

		response.setStatus(429);
		return false;
	}
}
