import com.guicedee.client.services.config.IGuiceScanModuleInclusions;
import com.jwebmp.plugins.pace.implementations.PaceModuleInclusions;

module com.jwebmp.plugins.pace {

	exports com.jwebmp.plugins.pace;
	exports com.jwebmp.plugins.pace.preloadedthemes;

	requires transitive com.jwebmp.core;
	requires transitive com.jwebmp.client;
	requires transitive com.jwebmp.core.base.angular.client;
	requires jakarta.validation;
	requires com.fasterxml.jackson.annotation;

	provides com.jwebmp.core.services.IPageConfigurator with com.jwebmp.plugins.pace.PaceLoaderPageConfigurator;
	provides IGuiceScanModuleInclusions with PaceModuleInclusions;

	opens com.jwebmp.plugins.pace to tools.jackson.databind, com.google.guice, com.jwebmp.core;
	opens com.jwebmp.plugins.pace.preloadedthemes to tools.jackson.databind, com.jwebmp.core;
	opens com.jwebmp.plugins.pace.implementations to com.google.guice;
}
