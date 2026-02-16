package cto.shortly.shortner.rateLimit;

import java.time.Instant;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import org.springframework.stereotype.Service;

@Service
public class IpRateLimiterService {
	private static final long WINDOW_MILLIS = 60_000L;
	private static final int MAX_REQUESTS = 100;

	private final ConcurrentHashMap<String, Deque<Long>> requestsByIp = new ConcurrentHashMap<>();

	public boolean allow(String ip) {
		long now = Instant.now().toEpochMilli();
		Deque<Long> queue = requestsByIp.computeIfAbsent(ip, key -> new ConcurrentLinkedDeque<>());

		synchronized (queue) {
			long threshold = now - WINDOW_MILLIS;
			while (!queue.isEmpty() && queue.peekFirst() < threshold) {
				queue.pollFirst();
			}
			if (queue.size() >= MAX_REQUESTS) {
				return false;
			}
			queue.addLast(now);
			return true;
		}
	}
}
