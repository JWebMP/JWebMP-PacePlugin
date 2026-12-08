/*
 * Copyright (C) 2017 GedMarc
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.jwebmp.plugins.pace;

import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.html.Script;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.plugins.PluginStatus;
import com.jwebmp.core.services.IPage;
import com.jwebmp.core.services.IPageConfigurator;
import jakarta.validation.constraints.NotNull;

/**
 * Registers the {@code pace-js} npm package, its script and the default theme with the Angular build, and renders
 * the configured {@link PaceLoaderOptions} as {@code window.paceOptions} ahead of the Pace script.
 * <p>
 * The default theme is {@code flash} in red (the previous Java default). To use another theme or colour, declare a
 * replacement stylesheet on any class the Guiced scan or page configurator discovery can see:
 * <pre>{@code
 * @NgStyleSheet(value = "node_modules/pace-js/themes/blue/pace-theme-bounce.css",
 *                replaces = PaceLoaderPageConfigurator.THEME_STYLESHEET_NAME)
 * }</pre>
 * {@link com.jwebmp.plugins.pace.preloadedthemes.PaceTheme#stylesheetPath(PaceThemeColour)} returns the valid path for
 * every theme and colour.
 * <p>
 * Pace wraps {@code XMLHttpRequest}, {@code WebSocket} and the history API globally, so it also observes the Vert.x
 * STOMP bridge and Angular router navigation. Use {@link PaceLoaderOptions#setTrackWebSockets(boolean)} to stop a
 * long-lived socket from holding the bar open.
 *
 * @author GedMarc
 * @since 13 Feb 2017
 */
@PluginInformation(pluginName = "Pace Loader",
		pluginUniqueName = "pace-loader",
		pluginDescription = "Pace is a Javascript and CSS library to automatically add beautiful progress and activity indicators for page loads and ajax navigation",
		pluginVersion = "1.3.1",
		pluginDependancyUniqueIDs = "",
		pluginCategories = "js, loader, pace",
		pluginSubtitle = "Automatically add a progress bar to your site",
		pluginGitUrl = "https://github.com/JWebMP/JWebMP-PacePlugin",
		pluginSourceUrl = "https://github.com/CodeByZach/pace",
		pluginWikiUrl = "https://github.com/JWebMP/JWebMP-PacePlugin/wiki",
		pluginOriginalHomepage = "https://codebyzach.github.io/pace/",
		pluginDownloadUrl = "https://mvnrepository.com/artifact/com.jwebmp.plugins/pace",
		pluginIconUrl = "",
		pluginIconImageUrl = "",
		pluginLastUpdatedDate = "2026/12/09",
		pluginGroupId = "com.jwebmp.plugins",
		pluginArtifactId = "pace",
		pluginModuleName = "com.jwebmp.plugins.pace",
		pluginStatus = PluginStatus.DevelopmentStarted
)
@TsDependency(value = "pace-js", version = "^1.3.1")
@NgScript(name = PaceLoaderPageConfigurator.SCRIPT_NAME, value = "node_modules/pace-js/pace.min.js", sortOrder = 1)
@NgStyleSheet(name = PaceLoaderPageConfigurator.THEME_STYLESHEET_NAME,
		value = "node_modules/pace-js/themes/red/pace-theme-flash.css", sortOrder = 1)
public class PaceLoaderPageConfigurator
		implements IPageConfigurator<PaceLoaderPageConfigurator>
{
	/**
	 * The name of the Pace script asset
	 */
	public static final String SCRIPT_NAME = "Pace";
	/**
	 * The name of the theme stylesheet asset; use it as {@code replaces} to change the theme
	 */
	public static final String THEME_STYLESHEET_NAME = "Pace Theme";
	/**
	 * The statement the options are rendered into
	 */
	public static final String OPTIONS_ASSIGNMENT = "window.paceOptions = ";

	/**
	 * If this configurator is enabled
	 */
	private static boolean enabled = true;
	private static PaceLoaderOptions<?> options;

	public PaceLoaderPageConfigurator()
	{
		//Nothing Needed
	}

	/**
	 * Method isEnabled returns the enabled of this PaceLoaderPageConfigurator object.
	 * <p>
	 * If this configurator is enabled
	 *
	 * @return the enabled (type boolean) of this PaceLoaderPageConfigurator object.
	 */
	public static boolean isEnabled()
	{
		return PaceLoaderPageConfigurator.enabled;
	}

	/**
	 * Method setEnabled sets the enabled of this PaceLoaderPageConfigurator object.
	 *
	 * @param mustEnable
	 * 		the enabled of this PaceLoaderPageConfigurator object.
	 */
	public static void setEnabled(boolean mustEnable)
	{
		PaceLoaderPageConfigurator.enabled = mustEnable;
	}

	/**
	 * @return the options rendered as {@code window.paceOptions}, or null when the Pace defaults apply
	 */
	public static PaceLoaderOptions<?> getOptions()
	{
		return PaceLoaderPageConfigurator.options;
	}

	/**
	 * Sets the options rendered as {@code window.paceOptions}
	 *
	 * @param options
	 * 		the options, or null to leave the Pace defaults in place
	 */
	public static void setOptions(PaceLoaderOptions<?> options)
	{
		PaceLoaderPageConfigurator.options = options;
	}

	@NotNull
	@Override
	public IPage<?> configure(IPage<?> page)
	{
		PaceLoaderOptions<?> configured = PaceLoaderPageConfigurator.options;
		if (configured == null)
		{
			return page;
		}
		String rendered = configured.toString();
		if (rendered.isBlank())
		{
			return page;
		}
		String statement = OPTIONS_ASSIGNMENT + rendered + ";";
		boolean present = page.getHead()
				.getChildren()
				.stream()
				.anyMatch(child -> child instanceof Script<?, ?> script &&
						script.getText(0)
								.toString()
								.contains(OPTIONS_ASSIGNMENT));
		if (!present)
		{
			Script<?, ?> script = new Script<>();
			script.setJavascript(statement);
			page.getHead()
					.add(script);
		}
		return page;
	}

	@Override
	public boolean enabled()
	{
		return PaceLoaderPageConfigurator.enabled;
	}

}
