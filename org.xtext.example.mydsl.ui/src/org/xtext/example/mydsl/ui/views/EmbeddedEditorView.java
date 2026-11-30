package org.xtext.example.mydsl.ui.views;


import org.eclipse.emf.common.util.URI;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.codemining.ICodeMiningProvider;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.part.ViewPart;
import org.eclipse.xtext.resource.XtextResource;
import org.eclipse.xtext.resource.XtextResourceSet;
import org.eclipse.xtext.ui.editor.XtextSourceViewer;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditor;
import org.eclipse.xtext.ui.editor.embedded.IEditedResourceProvider;
import org.xtext.example.mydsl.ui.internal.MydslActivator;

import com.google.inject.Injector;


public class EmbeddedEditorView extends ViewPart {

	/**
	 * The ID of the view as specified by the extension.
	 */
	public static final String ID = "org.xtext.example.mydsl.ui.views.EmbeddedEditorView";

	public static final String DSL_TEXT = """
			Hello world!
			Hello World!

			Hello xtext!
			Hello Xtext!

			Hello foo!
			Hello Foo
			""".trim();


	@Override
	public void createPartControl(Composite parent) {
		Injector injector = MydslActivator.getInstance().getInjector(MydslActivator.ORG_XTEXT_EXAMPLE_MYDSL_MYDSL);

		EmbeddedEditorFactory factory = new EmbeddedEditorFactory();
		injector.injectMembers(factory);

		EmbeddedEditor embeddedEditor = factory
				.newEditor(createResourceProvider(injector))
				.readOnly()
				.showErrorAndWarningAnnotations()
				.showLineNumbers()
				.showOverviewRuler()
				.withParent(parent);

		// Seed the editor with the file's current content.
		// prefix="" and suffix="" mean the entire visible region is editable.
		/*EmbeddedEditorModelAccess modelAccess =*/ embeddedEditor.createPartialEditor(
				"",       // prefix  – invisible, read-only region above
				DSL_TEXT,  // editable middle region (pre-populated)
				"",       // suffix  – invisible, read-only region below
				false);   // insertLineBreaks between sections


		// add codemining support
		XtextSourceViewer viewer = embeddedEditor.getViewer();
		ICodeMiningProvider codeMiningProvider = injector.getInstance(ICodeMiningProvider.class);
		viewer.setCodeMiningProviders(new ICodeMiningProvider[]{ codeMiningProvider });

		// Use the same font as regular Eclipse text editors
		viewer.getTextWidget().setFont(JFaceResources.getFont(JFaceResources.TEXT_FONT));

		triggerValidation(embeddedEditor.getDocument());
	}

	private void triggerValidation(IDocument document) {
		// Save the original text
		String text = document.get();

		// Temporarily append a space and then restore the text to trigger the change event
		document.set(text + " ");
		document.set(text);
	}

	private IEditedResourceProvider createResourceProvider(final Injector injector) {
		return new IEditedResourceProvider() {
			@Override
			public XtextResource createResource() {
				XtextResourceSet resourceSet = injector.getInstance(XtextResourceSet.class);
				URI uri = URI.createURI("test.mydsl");
				return (XtextResource) resourceSet.createResource(uri);
			}
		};
	}

	@Override
	public void setFocus() {

	}
}
