package com.jwebmp.plugins.pace;

import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.services.AnnotationHelper;
import com.jwebmp.core.base.angular.client.services.PageConfiguratorAnnotations;
import com.jwebmp.plugins.pace.preloadedthemes.PaceTheme;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Reads the assets the way the Angular generator does: through the global annotation collection that backs the
 * generated package.json and angular.json.
 */
class PaceAssetMetadataTest
{
	@Test
	void generatorSeesPaceJsAtOrAfterTheSecurityFix()
	{
		// The generator reads TsDependency from scanned classes plus page configurator providers
		List<TsDependency> dependencies = PageConfiguratorAnnotations.unscanned(TsDependency.class, Set.of())
		                                                             .stream()
		                                                             .filter(d -> d.value()
		                                                                           .equals("pace-js"))
		                                                             .toList();
		assertEquals(1, dependencies.size(), () -> dependencies.toString());
		String version = dependencies.get(0)
		                             .version();
		assertTrue(version.startsWith("^"), "Expected a caret range so patch fixes are accepted: " + version);
		String[] parts = version.substring(1)
		                        .split("\\.");
		int major = Integer.parseInt(parts[0]);
		int minor = Integer.parseInt(parts[1]);
		int patch = Integer.parseInt(parts[2]);
		// GHSA-5fmc-v4p3-pqpg is fixed in 1.3.0; 1.3.1 fixes eventLag:false never finishing
		assertTrue(major > 1 || (major == 1 && (minor > 3 || (minor == 3 && patch >= 1))),
		           "pace-js must be declared at 1.3.1 or later, was " + version);
	}

	@Test
	void generatorSeesTheScriptAndDefaultThemeFromNodeModules()
	{
		List<String> scripts = AnnotationHelper.instance.getGlobalAnnotations(NgScript.class)
		                                                .stream()
		                                                .map(NgScript::value)
		                                                .filter(value -> value.startsWith("node_modules/pace-js/"))
		                                                .toList();
		assertEquals(List.of("node_modules/pace-js/pace.min.js"), scripts);

		List<NgStyleSheet> styles = AnnotationHelper.instance.getGlobalAnnotations(NgStyleSheet.class)
		                                                     .stream()
		                                                     .filter(value -> value.value()
		                                                                           .startsWith("node_modules/pace-js/"))
		                                                     .toList();
		assertEquals(1, styles.size());
		assertEquals(PaceLoaderPageConfigurator.THEME_STYLESHEET_NAME, styles.get(0)
		                                                                     .name());
		assertEquals(PaceTheme.Flash.stylesheetPath(PaceThemeColour.Red), styles.get(0)
		                                                                        .value(),
		             "The static default must match the typed theme API");
	}

	@Test
	void noLegacyBowerAssetsAreReferenced()
	{
		String all = AnnotationHelper.instance.getGlobalAnnotations(NgScript.class) + "" +
				AnnotationHelper.instance.getGlobalAnnotations(NgStyleSheet.class);
		assertFalse(all.contains("bower_components/PACE"), all);
	}
}
