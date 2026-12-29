package ironparty;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class UiLanguageTest
{
	@Test
	public void translatesDisplayTextAndKeepsNames()
	{
		String message = "Pickups";
		assertEquals(UiLanguage.ENGLISH, new IronPartyConfig() {}.language());
		assertEquals(message, UiLanguage.ENGLISH.text(message));
		assertEquals("Coletas", UiLanguage.PORTUGUESE.text(message));
		assertEquals("Recogidas", UiLanguage.SPANISH.text(message));
		for (UiLanguage language : UiLanguage.values())
		{
			assertEquals("Player 123", language.text("Player 123"));
		}
	}
}
