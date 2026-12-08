package com.jwebmp.plugins.pace;

import com.jwebmp.core.Page;
import com.jwebmp.core.annotations.PageConfiguration;

/**
 * The page the Vert.x connector serves in the tests. It must be a top-level class; the connector skips static
 * nested pages.
 */
@PageConfiguration(url = "/pace-fixture")
public class PaceFixturePage
		extends Page<PaceFixturePage>
{
	public PaceFixturePage()
	{
		super("Pace fixture");
	}
}
