package org.xtext.example.mydsl.ui.tests

import org.eclipse.xtext.testing.InjectWith
import org.eclipse.xtext.testing.extensions.InjectionExtension
import org.eclipse.xtext.ui.testing.AbstractFoldingTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.^extension.ExtendWith

@ExtendWith(InjectionExtension)
@InjectWith(MyDslUiInjectorProvider)
class MyDslFoldingTest extends AbstractFoldingTest {

	@Test def test001() {
		'''
			[>Hello {
				from Tamas to { Xtext }
			}<]
		'''.testFoldingRegions
	}

	@Test def test002() {
		'''
			[>Hello {
				from Tamas to { Eclipse Xtext }
			}<]
		'''.testFoldingRegions
	}

	// This test case demonstrates how the folding regions are expected to be calculated
	@Test def test003() {
		'''
			[>Hello {
			[>	from Tamas to {
					Eclipse
					Xtext
				}<]
			}<]
		'''.testFoldingRegions
	}

}