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

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * The window options for the pace loader, rendered as the object assigned to {@code window.paceOptions}.
 * <p>
 * Only options that were explicitly set are rendered, so an untouched instance leaves every Pace default in place.
 * The {@code ajax}, {@code document}, {@code eventLag} and {@code elements} monitors are on by default in Pace and
 * can only be switched off: passing {@code true} keeps the Pace defaults (and renders nothing), because Pace
 * replaces its nested default object with a literal {@code true} and would then fail to read its own settings.
 * <p>
 * The Pace {@code className} option is deliberately not exposed. Before pace-js 1.3.0 it was an HTML injection
 * vector (GHSA-5fmc-v4p3-pqpg).
 *
 * @param <J> the fluent return type
 */
public class PaceLoaderOptions<J extends PaceLoaderOptions<J>>
		extends JavaScriptPart<J>
{
	/**
	 * Pace's own default for {@code restartOnRequestAfter}, in milliseconds
	 */
	public static final int DEFAULT_RESTART_ON_REQUEST_AFTER = 500;

	/**
	 * Characters that would end a script element or break out of the rendered object literal
	 */
	private static final Pattern UNSAFE_SELECTOR = Pattern.compile("[<>\\u0000-\\u001F]");

	@JsonProperty("elements")
	private Boolean elements;
	@JsonProperty("restartOnRequestAfter")
	private Object restartOnRequestAfter;
	@JsonIgnore
	private Boolean ajax;
	@JsonProperty("document")
	private Boolean document;
	@JsonProperty("eventLag")
	private Boolean eventLag;
	@JsonProperty("restartOnPushState")
	private Boolean restartOnPushState;
	@JsonProperty("startOnPageLoad")
	private Boolean startOnPageLoad;
	@JsonProperty("minTime")
	private Integer minTime;
	@JsonProperty("ghostTime")
	private Integer ghostTime;
	@JsonProperty("target")
	private String target;
	@JsonIgnore
	private Boolean trackWebSockets;

	public PaceLoaderOptions()
	{
		//Nothing Needed
	}

	/**
	 * @return true unless the element monitor was switched off
	 */
	@JsonIgnore
	public boolean isElements()
	{
		return !Boolean.FALSE.equals(elements);
	}

	/**
	 * Sets the element monitor. {@code false} switches it off, {@code true} keeps the Pace default.
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setElements(boolean elements)
	{
		this.elements = elements ? null : Boolean.FALSE;
		return (J) this;
	}

	/**
	 * @return true unless restarting on requests was switched off
	 */
	@JsonIgnore
	public boolean isRestartOnRequestAfter()
	{
		return !Boolean.FALSE.equals(restartOnRequestAfter);
	}

	/**
	 * {@code false} stops Pace restarting for requests started after the page is ready; {@code true} keeps the Pace
	 * default of {@value #DEFAULT_RESTART_ON_REQUEST_AFTER} milliseconds.
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setRestartOnRequestAfter(boolean restartOnRequestAfter)
	{
		this.restartOnRequestAfter = restartOnRequestAfter ? null : Boolean.FALSE;
		return (J) this;
	}

	/**
	 * Restarts Pace for requests that start more than the given milliseconds after the previous one.
	 *
	 * @param milliseconds zero or greater
	 *
	 * @throws IllegalArgumentException when the value is negative
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setRestartOnRequestAfter(int milliseconds)
	{
		this.restartOnRequestAfter = requireNotNegative("restartOnRequestAfter", milliseconds);
		return (J) this;
	}

	/**
	 * @return true unless the ajax monitor was switched off
	 */
	@JsonIgnore
	public boolean isAjax()
	{
		return !Boolean.FALSE.equals(ajax);
	}

	/**
	 * Sets the ajax monitor. {@code false} switches it off, {@code true} keeps the Pace default.
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setAjax(boolean ajax)
	{
		this.ajax = ajax ? null : Boolean.FALSE;
		return (J) this;
	}

	/**
	 * @return true unless the document ready-state monitor was switched off
	 */
	@JsonIgnore
	public boolean isDocument()
	{
		return !Boolean.FALSE.equals(document);
	}

	/**
	 * Sets the document monitor. {@code false} switches it off, {@code true} keeps the Pace default.
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setDocument(boolean document)
	{
		this.document = document ? null : Boolean.FALSE;
		return (J) this;
	}

	/**
	 * @return true unless the event loop lag monitor was switched off
	 */
	@JsonIgnore
	public boolean isEventLag()
	{
		return !Boolean.FALSE.equals(eventLag);
	}

	/**
	 * Sets the event loop lag monitor. {@code false} switches it off (the usual fix for a bar that never finishes
	 * on a busy page), {@code true} keeps the Pace default.
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setEventLag(boolean eventLag)
	{
		this.eventLag = eventLag ? null : Boolean.FALSE;
		return (J) this;
	}

	/**
	 * @return true unless restarting on history pushState was switched off
	 */
	@JsonIgnore
	public boolean isRestartOnPushState()
	{
		return !Boolean.FALSE.equals(restartOnPushState);
	}

	/**
	 * Whether Pace restarts when the history API navigates (Angular router navigation). Rendered when set.
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setRestartOnPushState(boolean restartOnPushState)
	{
		this.restartOnPushState = restartOnPushState;
		return (J) this;
	}

	/**
	 * @return true unless starting on page load was switched off
	 */
	@JsonIgnore
	public boolean isStartOnPageLoad()
	{
		return !Boolean.FALSE.equals(startOnPageLoad);
	}

	/**
	 * Whether Pace starts as soon as its script loads. Rendered when set.
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setStartOnPageLoad(boolean startOnPageLoad)
	{
		this.startOnPageLoad = startOnPageLoad;
		return (J) this;
	}

	/**
	 * Whether Pace tracks WebSocket traffic as progress (Pace default is true). Applies to the nested
	 * {@code ajax.trackWebSockets} setting; keep it false when the page holds a long-lived WebSocket such as the
	 * Vert.x STOMP bridge so the bar can finish.
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setTrackWebSockets(boolean trackWebSockets)
	{
		this.trackWebSockets = trackWebSockets;
		return (J) this;
	}

	/**
	 * @return true unless WebSocket tracking was switched off
	 */
	@JsonIgnore
	public boolean isTrackWebSockets()
	{
		return !Boolean.FALSE.equals(trackWebSockets);
	}

	/**
	 * The minimum time, in milliseconds, the bar is shown.
	 *
	 * @throws IllegalArgumentException when the value is negative
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setMinTime(int minTime)
	{
		this.minTime = requireNotNegative("minTime", minTime);
		return (J) this;
	}

	/**
	 * The time, in milliseconds, the bar stays after completing.
	 *
	 * @throws IllegalArgumentException when the value is negative
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setGhostTime(int ghostTime)
	{
		this.ghostTime = requireNotNegative("ghostTime", ghostTime);
		return (J) this;
	}

	/**
	 * The CSS selector of the element the bar is attached to (Pace default is {@code body}).
	 *
	 * @throws IllegalArgumentException when the selector is blank, or contains angle brackets or control characters
	 */
	@NotNull
	@SuppressWarnings("unchecked")
	public J setTarget(@NotNull String target)
	{
		Objects.requireNonNull(target, "target");
		if (target.isBlank() || UNSAFE_SELECTOR.matcher(target).find())
		{
			throw new IllegalArgumentException("Invalid pace target selector: " + target);
		}
		this.target = target;
		return (J) this;
	}

	/**
	 * @return the target selector, or null for the Pace default
	 */
	@JsonIgnore
	public String getTarget()
	{
		return target;
	}

	/**
	 * The rendered {@code ajax} value: {@code false} when switched off, a nested object when WebSocket tracking was
	 * configured, otherwise absent.
	 */
	@JsonProperty("ajax")
	Object ajaxValue()
	{
		if (Boolean.FALSE.equals(ajax))
		{
			return Boolean.FALSE;
		}
		if (trackWebSockets != null)
		{
			return Map.of("trackWebSockets", trackWebSockets);
		}
		return null;
	}

	private static int requireNotNegative(String name, int value)
	{
		if (value < 0)
		{
			throw new IllegalArgumentException(name + " must not be negative: " + value);
		}
		return value;
	}
}
