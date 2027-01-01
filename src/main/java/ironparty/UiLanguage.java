package ironparty;

public enum UiLanguage
{
	ENGLISH("English"),
	PORTUGUESE("Portugu\u00eas"),
	SPANISH("Espa\u00f1ol");

	private final String label;

	UiLanguage(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}

	String text(String value)
	{
		if (this == ENGLISH || value == null)
		{
			return value;
		}

		switch (value)
		{
			case "Clear history": return this == PORTUGUESE ? "Limpar hist\u00f3rico" : "Borrar historial";
			case "Waiting for party pickups": return this == PORTUGUESE ? "Aguardando coletas" : "Esperando recogidas";
			case "Pickups": return this == PORTUGUESE ? "Coletas" : "Recogidas";
			case "Players": return this == PORTUGUESE ? "Jogadores" : "Jugadores";
			case "Potion reserved for its iron.": return this == PORTUGUESE ? "Esta po\u00e7\u00e3o pertence ao iron que morreu." : "Esta poci\u00f3n pertenece al iron que muri\u00f3.";
			case "Iron: ": return "Ironman: ";
			default: break;
		}
		return value;
	}
}
