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
			case "Iron: ": return "Ironman: ";
			default: break;
		}
		return value;
	}
}
