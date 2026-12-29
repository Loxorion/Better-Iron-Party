package ironparty;

import java.awt.BorderLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SettingsLanguageTest
{
	@Test
	public void switchLanguageInPlaceAndRestoreEnglish() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			JPanel form = new JPanel(new BorderLayout());
			JLabel name = new JLabel("Change Take priority");
			name.setToolTipText("Original help");
			JCheckBox option = new JCheckBox();
			option.setSelected(true);
			form.add(name, BorderLayout.WEST);
			form.add(option, BorderLayout.EAST);
			SettingsLanguage.apply(form, UiLanguage.PORTUGUESE);
			assertEquals("Alterar prioridade de Take", name.getText());
			assertTrue(name.getToolTipText().contains("Desative para manter Take na posi\u00e7\u00e3o normal em todas as contas, inclusive iron."));
			SettingsLanguage.apply(form, UiLanguage.SPANISH);
			assertEquals("Cambiar prioridad de Take", name.getText());
			assertTrue(name.getToolTipText().contains("Desactiva esta opci\u00f3n para conservar la posici\u00f3n normal de Take en todas las cuentas, incluidas las iron."));
			SettingsLanguage.apply(form, UiLanguage.ENGLISH);
			assertEquals("Change Take priority", name.getText());
			assertEquals("Original help", name.getToolTipText());
			assertTrue(option.isSelected());
		});
	}
}
