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
package com.jwebmp.plugins.pace.preloadedthemes;

import com.jwebmp.plugins.pace.PaceThemeColour;

import java.util.Objects;

/**
 * Specifies a valid pace theme.
 * <p>
 * Each theme is a stylesheet shipped in the {@code pace-js} npm package at
 * {@code themes/<colour>/pace-theme-<name>.css}. The Angular build serves them from {@code node_modules}; use
 * {@link #stylesheetPath(PaceThemeColour)} to obtain the path for the theme and colour combination you want, and
 * see {@link com.jwebmp.plugins.pace.PaceLoaderPageConfigurator#THEME_STYLESHEET_NAME} for replacing the default.
 *
 * @author GedMarc
 */
public enum PaceTheme
{
	Barbershop("barber-shop"),
	BigCounter("big-counter"),
	Bounce("bounce"),
	CenterAtom("center-atom"),
	CenterCircle("center-circle"),
	/**
	 * Kept for source compatibility, the upstream theme is spelled radar
	 *
	 * @deprecated use {@link #CenterRadar}
	 */
	@Deprecated
	CenterRader("center-radar"),
	CenterRadar("center-radar"),
	CenterSimple("center-simple"),
	CornerIndicator("corner-indicator"),
	FillLeft("fill-left"),
	Flash("flash"),
	FlatTop("flat-top"),
	LoadingProgressBar("loading-bar"),
	MacOSX("mac-osx"),
	Material("material"),
	Minimal("minimal");

	/**
	 * The package folder that holds the stylesheets, relative to the Angular workspace
	 */
	public static final String PACKAGE_ROOT = "node_modules/pace-js";

	private final String fileStem;
	private PaceThemeColour themeColour = PaceThemeColour.Red;

	PaceTheme(String fileStem)
	{
		this.fileStem = fileStem;
	}

	/**
	 * Returns the stylesheet path for this theme in the given colour
	 *
	 * @param colour the colour variant, never null
	 *
	 * @return the path relative to the Angular workspace
	 */
	public String stylesheetPath(PaceThemeColour colour)
	{
		Objects.requireNonNull(colour, "colour");
		return PACKAGE_ROOT + "/themes/" + colour + "/pace-theme-" + fileStem + ".css";
	}

	/**
	 * Returns the stylesheet path for this theme in its current colour
	 *
	 * @return the path relative to the Angular workspace
	 */
	public String getStylesheetPath()
	{
		return stylesheetPath(themeColour);
	}

	/**
	 * Gets the pace theme colour applied
	 *
	 * @return the colour, red by default
	 */
	public PaceThemeColour getThemeColour()
	{
		return themeColour;
	}

	/**
	 * Sets the pace theme colour applied
	 *
	 * @param themeColour the colour, never null
	 *
	 * @return this theme
	 */
	public PaceTheme setThemeColour(PaceThemeColour themeColour)
	{
		this.themeColour = Objects.requireNonNull(themeColour, "themeColour");
		return this;
	}

}
