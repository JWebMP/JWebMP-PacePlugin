package com.jwebmp.plugins.pace;

import com.guicedee.client.IGuiceContext;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.ServerSocket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Starts the real Guiced Vert.x HTTP server through the JWebMP Vert.x connector and fetches a page over loopback,
 * the same entry point the shared core-vertx fixture uses.
 */
class PaceVertxPageTest
{
	private static int port;

	@BeforeAll
	static void startServer() throws Exception
	{
		try (ServerSocket free = new ServerSocket(0))
		{
			port = free.getLocalPort();
		}
		System.setProperty("HTTP_ENABLED", "true");
		System.setProperty("HTTP_HOST", "127.0.0.1");
		System.setProperty("HTTP_PORT", Integer.toString(port));
		IGuiceContext.instance()
		             .inject();
	}

	@AfterAll
	static void stopServer()
	{
		IGuiceContext.instance()
		             .destroy();
	}

	@AfterEach
	void resetConfigurator()
	{
		PaceLoaderPageConfigurator.setOptions(null);
		PaceLoaderPageConfigurator.setEnabled(true);
	}

	/**
	 * A fetched response; JDK HttpURLConnection lives in java.base so the patched module needs no extra reads
	 */
	private record Response(int statusCode, String body)
	{
	}

	/**
	 * The Guiced server finishes binding on the Vert.x event loop after the injector returns, so retry the first
	 * connections until it is listening.
	 */
	private static Response get(String path) throws Exception
	{
		long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
		while (true)
		{
			HttpURLConnection connection = (HttpURLConnection) URI.create("http://127.0.0.1:" + port + path)
			                                                      .toURL()
			                                                      .openConnection();
			connection.setConnectTimeout(5000);
			connection.setReadTimeout(10000);
			try
			{
				int status = connection.getResponseCode();
				InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
				String body = stream == null ? "" : new String(stream.readAllBytes(), StandardCharsets.UTF_8);
				return new Response(status, body);
			}
			catch (ConnectException notListeningYet)
			{
				if (System.nanoTime() > deadline)
				{
					throw notListeningYet;
				}
				Thread.sleep(100);
			}
			finally
			{
				connection.disconnect();
			}
		}
	}

	@Test
	void servedPageCarriesTheSerialisedPaceOptionsBeforeTheBody() throws Exception
	{
		PaceLoaderPageConfigurator.setOptions(new PaceLoaderOptions<>().setEventLag(false)
		                                                              .setTrackWebSockets(false)
		                                                              .setMinTime(400)
		                                                              .setRestartOnRequestAfter(false)
		                                                              .setTarget("#app-root"));
		Response response = get("/pace-fixture");
		assertEquals(200, response.statusCode(), response::body);
		String html = response.body();

		Matcher script = Pattern.compile("<script[^>]*>\\s*window\\.paceOptions\\s*=\\s*(\\{.*?\\});\\s*</script>",
		                                 Pattern.DOTALL)
		                        .matcher(html);
		assertTrue(script.find(), () -> "paceOptions script missing in " + html);
		String options = script.group(1);
		assertTrue(options.matches("(?s).*\"eventLag\"\s*:\s*false.*"), options);
		assertTrue(options.matches("(?s).*\"restartOnRequestAfter\"\s*:\s*false.*"), options);
		assertTrue(options.matches("(?s).*\"minTime\"\s*:\s*400.*"), options);
		assertTrue(options.matches("(?s).*\"target\"\s*:\s*\"#app-root\".*"), options);
		assertTrue(options.matches("(?s).*\"ajax\"\\s*:\\s*\\{\\s*\"trackWebSockets\"\\s*:\\s*false\\s*\\}.*"), options);
		assertTrue(html.indexOf("window.paceOptions") < html.indexOf("<body"),
		           "Options must be rendered in the head, before any script that loads pace");
	}

	@Test
	void servedPageHasNoPaceOptionsWhenNoneAreConfiguredOrThePluginIsDisabled() throws Exception
	{
		Response untouched = get("/pace-fixture");
		assertEquals(200, untouched.statusCode());
		assertFalse(untouched.body()
		                     .contains("paceOptions"), "Defaults must not render anything");

		PaceLoaderPageConfigurator.setOptions(new PaceLoaderOptions<>().setEventLag(false));
		PaceLoaderPageConfigurator.setEnabled(false);
		assertFalse(get("/pace-fixture").body()
		                                .contains("paceOptions"), "A disabled configurator must not render");
	}

	@Test
	void unknownRouteIsNotServed() throws Exception
	{
		assertEquals(404, get("/no-such-page").statusCode());
	}
}
