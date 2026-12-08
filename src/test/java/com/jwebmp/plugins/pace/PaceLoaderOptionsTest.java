package com.jwebmp.plugins.pace;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaceLoaderOptionsTest
{
	private static String compact(Object options)
	{
		return options.toString()
		              .replaceAll("\\s+", "");
	}

	@Test
	void untouchedOptionsRenderNothingSoPaceDefaultsApply()
	{
		PaceLoaderOptions<?> options = new PaceLoaderOptions<>();
		assertEquals("", options.toString());
		assertTrue(options.isAjax() && options.isDocument() && options.isEventLag() && options.isElements());
		assertTrue(options.isRestartOnPushState() && options.isRestartOnRequestAfter());
	}

	@Test
	void switchedOffMonitorsAreRenderedAsFalse()
	{
		PaceLoaderOptions<?> options = new PaceLoaderOptions<>().setAjax(false)
		                                                       .setDocument(false)
		                                                       .setEventLag(false)
		                                                       .setElements(false)
		                                                       .setRestartOnPushState(false)
		                                                       .setRestartOnRequestAfter(false);
		String json = compact(options);
		for (String key : new String[]{"ajax", "document", "eventLag", "elements", "restartOnPushState",
		                               "restartOnRequestAfter"})
		{
			assertTrue(json.contains("\"" + key + "\":false"), key + " in " + json);
		}
		assertFalse(options.isAjax());
	}

	@Test
	void enablingAMonitorKeepsPaceDefaultsInsteadOfRenderingTrue()
	{
		// Pace replaces its nested default object with a literal true and then fails reading ajax.trackMethods
		PaceLoaderOptions<?> options = new PaceLoaderOptions<>().setAjax(false)
		                                                       .setAjax(true);
		assertEquals("", options.toString());
	}

	@Test
	void numericAndNestedOptionsAreRendered()
	{
		PaceLoaderOptions<?> options = new PaceLoaderOptions<>().setMinTime(300)
		                                                       .setGhostTime(0)
		                                                       .setRestartOnRequestAfter(750)
		                                                       .setTrackWebSockets(false)
		                                                       .setTarget("#app-root")
		                                                       .setStartOnPageLoad(false);
		String json = compact(options);
		assertTrue(json.contains("\"minTime\":300"), json);
		assertTrue(json.contains("\"ghostTime\":0"), json);
		assertTrue(json.contains("\"restartOnRequestAfter\":750"), json);
		assertTrue(json.contains("\"ajax\":{\"trackWebSockets\":false}"), json);
		assertTrue(json.contains("\"target\":\"#app-root\""), json);
		assertTrue(json.contains("\"startOnPageLoad\":false"), json);
		assertFalse(json.contains("className"), "className was the GHSA-5fmc-v4p3-pqpg injection vector");
	}

	@Test
	void ajaxOffWinsOverWebSocketTracking()
	{
		String json = compact(new PaceLoaderOptions<>().setTrackWebSockets(false)
		                                               .setAjax(false));
		assertTrue(json.contains("\"ajax\":false"), json);
		assertFalse(json.contains("trackWebSockets"), json);
	}

	@Test
	void negativeDurationsAreRejectedAndNotApplied()
	{
		PaceLoaderOptions<?> options = new PaceLoaderOptions<>();
		assertThrows(IllegalArgumentException.class, () -> options.setMinTime(-1));
		assertThrows(IllegalArgumentException.class, () -> options.setGhostTime(-250));
		assertThrows(IllegalArgumentException.class, () -> options.setRestartOnRequestAfter(-5));
		assertEquals("", options.toString(), "Rejected values must not leak into the output");
		assertDoesNotThrow(() -> options.setMinTime(0));
	}

	@Test
	void targetSelectorThatCouldBreakOutOfTheScriptIsRejected()
	{
		PaceLoaderOptions<?> options = new PaceLoaderOptions<>();
		assertThrows(IllegalArgumentException.class, () -> options.setTarget("</script><script>alert(1)</script>"));
		assertThrows(IllegalArgumentException.class, () -> options.setTarget("  "));
		assertThrows(IllegalArgumentException.class, () -> options.setTarget("body\n{"));
		assertThrows(NullPointerException.class, () -> options.setTarget(null));
		assertEquals("", options.toString());
		assertEquals("body", options.setTarget("body")
		                           .getTarget());
	}
}
