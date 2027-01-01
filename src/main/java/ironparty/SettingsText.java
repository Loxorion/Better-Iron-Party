package ironparty;

import java.util.Map;
import static java.util.Map.entry;

final class SettingsText
{
	private SettingsText()
	{
	}

	// English RuneLite title -> Portuguese and Spanish titles and optional help.
	static final Map<String, String[]> LABELS = Map.ofEntries(
		entry("Reset", new String[]{"Redefinir", "Restablecer"}),
		entry("Back", new String[]{"Voltar", "Volver"}),
		entry("Language / Idioma", new String[]{"Idioma", "Idioma",
			"Idioma do painel e das mensagens.",
			"Idioma del panel y los mensajes."}),
		entry("Change Take priority", new String[]{"Alterar prioridade de Take", "Cambiar prioridad de Take",
			"Desative para manter Take na posi\u00e7\u00e3o normal em todas as contas, inclusive iron.",
			"Desactiva esta opci\u00f3n para conservar la posici\u00f3n normal de Take en todas las cuentas, incluidas las iron."}),
		entry("Protect party drops", new String[]{"Proteger itens do grupo", "Proteger objetos del grupo",
			"Na Party, prioriza seus drops de iron em verde e mostra os de outro iron em cinza abaixo de Walk here.",
			"En la Party, prioriza tus objetos de iron en verde y muestra los de otro iron en gris debajo de Walk here."}),
		entry("Protect other items as iron", new String[]{"Proteger outros itens no iron", "Proteger otros objetos en iron",
			"Na conta iron, tamb\u00e9m reduz a prioridade de itens de outros jogadores no ch\u00e3o.",
			"En una cuenta iron, tambi\u00e9n reduce la prioridad de objetos ajenos del suelo."}),
		entry("Shift override", new String[]{"Ignorar com Shift", "Omitir con Shift",
			"Segure Shift para restaurar a prioridade normal de Take.",
			"Mant\u00e9n Shift para recuperar la prioridad normal de Take."}),
		entry("Mark drop tiles", new String[]{"Marcar pisos dos itens", "Marcar casillas de objetos",
			"Contorna os pisos com itens deixados por um iron.",
			"Dibuja el borde de las casillas con objetos de un iron."}),
		entry("Ground labels", new String[]{"Nomes no ch\u00e3o", "Etiquetas en el suelo",
			"Mostra o item e o nome do iron no ch\u00e3o, inclusive nos seus pr\u00f3prios drops.",
			"Muestra el objeto y el nombre del iron en el suelo, incluso en tus propios objetos."}),
		entry("Right-click names", new String[]{"Dono no clique direito", "Due\u00f1o en el men\u00fa",
			"Mostra o nome do iron no menu do ch\u00e3o.",
			"A\u00f1ade el nombre del iron al men\u00fa del suelo."}),
		entry("Share pickups", new String[]{"Compartilhar coletas", "Compartir recogidas",
			"Envia suas coletas confirmadas aos membros da Party do RuneLite.",
			"Env\u00eda tus recogidas confirmadas a la Party de RuneLite."}),
		entry("Pickup history", new String[]{"Hist\u00f3rico de coletas", "Historial de recogidas",
			"Mostra no painel as coletas dos membros da Party.",
			"Muestra en el panel las recogidas de los miembros de la Party."}),
		entry("Share iron drops", new String[]{"Compartilhar drops do iron", "Compartir objetos del iron",
			"Avisa o grupo quando o iron solta ou remove um item rastreado.",
			"Avisa al grupo cuando el iron deja o retira un objeto registrado."}),
		entry("Sync existing drops", new String[]{"Sincronizar itens no ch\u00e3o", "Sincronizar objetos del suelo",
			"Solicita e reenvia itens ativos ao entrar no grupo ou carregar uma sala.",
			"Solicita y reenv\u00eda objetos activos al entrar en el grupo o cargar una sala."})
	);
}
