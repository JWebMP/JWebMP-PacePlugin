package com.jwebmp.plugins.pace.implementations;

import com.guicedee.client.services.config.IGuiceScanModuleInclusions;
import jakarta.validation.constraints.NotNull;

import java.util.HashSet;
import java.util.Set;

/**
 * Includes the pace module in the Guice scan so its page configurator annotations are discovered.
 */
public class PaceModuleInclusions implements IGuiceScanModuleInclusions<PaceModuleInclusions>
{
	@Override
	public @NotNull Set<String> includeModules()
	{
		Set<String> set = new HashSet<>();
		set.add("com.jwebmp.plugins.pace");
		return set;
	}
}
