package com.jwebmp.plugins.pace.preloadedthemes;

import com.jwebmp.plugins.pace.PaceThemeColour;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaceThemeTest
{
	/**
	 * The theme files shipped in the pace-js 1.3.1 package, per colour directory
	 */
	private static final Set<String> SHIPPED = Set.of("barber-shop", "big-counter", "bounce", "center-atom",
	                                                  "center-circle", "center-radar", "center-simple",
	                                                  "corner-indicator", "fill-left", "flash", "flat-top",
	                                                  "loading-bar", "mac-osx", "material", "minimal");

	@AfterEach
	void restoreDefaultColour()
	{
		for (PaceTheme theme : PaceTheme.values())
		{
			theme.setThemeColour(PaceThemeColour.Red);
		}
	}

	@Test
	void everyThemeAndColourMapsToAShippedStylesheet()
	{
		Pattern path = Pattern.compile("node_modules/pace-js/themes/([a-z]+)/pace-theme-([a-z-]+)\\.css");
		Set<String> stems = new HashSet<>();
		for (PaceTheme theme : PaceTheme.values())
		{
			for (PaceThemeColour colour : PaceThemeColour.values())
			{
				var matcher = path.matcher(theme.stylesheetPath(colour));
				assertTrue(matcher.matches(), theme + "/" + colour);
				assertEquals(colour.toString(), matcher.group(1));
				assertTrue(SHIPPED.contains(matcher.group(2)), "Not shipped by pace-js: " + matcher.group(2));
				stems.add(matcher.group(2));
			}
		}
		assertEquals(SHIPPED, stems, "Every shipped theme should be reachable");
		assertEquals(10, PaceThemeColour.values().length);
	}

	@Test
	void themeColourDefaultsToRedAndDrivesTheCurrentPath()
	{
		assertEquals(PaceThemeColour.Red, PaceTheme.Bounce.getThemeColour());
		assertEquals("node_modules/pace-js/themes/red/pace-theme-bounce.css", PaceTheme.Bounce.getStylesheetPath());
		PaceTheme.Bounce.setThemeColour(PaceThemeColour.Orange);
		assertEquals("node_modules/pace-js/themes/orange/pace-theme-bounce.css", PaceTheme.Bounce.getStylesheetPath());
	}

	@Test
	void legacyMisspelledRadarThemeStillResolvesToTheRadarStylesheet()
	{
		@SuppressWarnings("deprecation") PaceTheme legacy = PaceTheme.CenterRader;
		assertEquals(PaceTheme.CenterRadar.stylesheetPath(PaceThemeColour.Blue),
		             legacy.stylesheetPath(PaceThemeColour.Blue));
	}

	@Test
	void missingColourIsRejected()
	{
		assertThrows(NullPointerException.class, () -> PaceTheme.Flash.setThemeColour(null));
		assertThrows(NullPointerException.class, () -> PaceTheme.Flash.stylesheetPath(null));
		assertEquals(PaceThemeColour.Red, PaceTheme.Flash.getThemeColour(), "A rejected colour must not be applied");
		assertTrue(Arrays.stream(PaceTheme.values())
		                 .allMatch(t -> t.getStylesheetPath()
		                                 .endsWith(".css")));
	}
}
