# Better Iron Party

[English](README.md) · [Português](README.pt-BR.md) · [Español](README.es.md)

### Conferir a mudança

Com o plugin ativo, escolha **Language / Idioma → Português**. A primeira linha passa a mostrar **Idioma**. Passe o mouse sobre a opção seguinte para ler a dica. A preferência fica salva no perfil.

### Preparar o grupo

1. Cada participante ativa **Party** e **Better Iron Party**. Entrem na mesma RuneLite Party e no mesmo mundo. O grupo formado dentro da raid por si só não transmite os dados.
2. Na engrenagem do Better Iron Party, escolha **Language / Idioma → Português**. O painel e as indicações de dono mudam de idioma. Os nomes dos itens, jogadores e ações do jogo são preservados.
3. Para testar, um iron usa **Drop** em uma poção, parado em um piso vazio. Quando o item ficar visível, o dono vê só o nome do item. O colega vê também o nome do iron. Clique com o botão direito para conferir antes de pegar.
4. Clique no crédito no rodapé do painel lateral para abrir o código no GitHub. Passe o mouse sobre o crédito das configurações para consultar o endereço.

### Escolher como pegar itens

Para manter a ordem habitual do menu e ver as marcações, desligue **Alterar prioridade de Take**. As preferências individuais continuam salvas. Para proteger o drop de outro iron, ligue essa opção e **Proteger itens do grupo**. Confira se **Walk here** aparece antes de **Take**. Com **Ignorar com Shift**, segure Shift antes de abrir o menu para recuperar a prioridade normal temporariamente.

| Opção | Efeito |
| --- | --- |
| Proteger outros itens no iron | Na conta iron, também reduz a prioridade de itens de terceiros que ficaram fora da lista sincronizada. Desative para limitar a proteção aos drops rastreados. |
| Marcar pisos dos itens | Contorna o piso do item. Desative se preferir só os nomes. |
| Nomes no chão | Exibe o item no chão e identifica o dono para os colegas. |
| Dono no clique direito | Acrescenta o dono ao alvo de Take no menu. |
| Compartilhar drops do iron | Anuncia ao grupo os drops rastreados do iron e suas remoções. |
| Sincronizar itens no chão | Solicita e reenvia drops ativos ao entrar no grupo ou carregar uma sala. Mantenha ligado nos dois clientes para chegadas tardias. |
| Compartilhar coletas | Envia as coletas confirmadas do jogador normal para a party. |
| Histórico de coletas | Abre o histórico no painel lateral. O botão Limpar histórico apaga a lista local. |

### Conferir quem pegou

O painel guarda até 60 eventos e agrupa por jogador e depois por item. Duas coletas de tubarão pelo mesmo jogador aparecem juntas com dois horários locais. O contador representa eventos. Quando o iron recolhe o próprio item, o histórico ignora a ação.

O cliente procura um único dono e uma única entrada daquele item no piso. Depois de **Take**, confirma o aumento no inventário e a redução da pilha ou o desaparecimento no chão, com o jogador no piso. A tentativa expira em 20 ticks. Depois da primeira mudança, a segunda precisa chegar até o tick seguinte. Itens iguais misturados, outro clique ou atraso podem impedir a confirmação.

Se a marca sumir, confira o mundo, a party, a visibilidade do item e as duas opções de sincronização. Se o item aparece e o histórico fica vazio, verifique **Compartilhar coletas** em quem pegou e **Histórico de coletas** em quem consulta. O grupo recebe mensagens de drops e coletas. O histórico serve para coordenar a equipe.

## Teste com duas contas

Use um item barato em um piso vazio. Espere o iron aparecer na lista da Party, selecione **Drop** manualmente e fique no mesmo lugar por três ticks. Com a proteção ligada, confira no cliente da conta normal se a opção de caminhar está acima de Take. Em seguida, teste uma coleta autorizada com Shift. O dono pode recolher um segundo item para confirmar que o histórico ignora a devolução. Ao trocar de sala, aguarde três ticks para a solicitação de sincronização. A duração restante do item é preservada. Uma pilha de 50 flechas coletada de uma vez gera um registro.

## Quando a coleta não aparece

| Sintoma | Onde conferir |
| --- | --- |
| Some ao mudar de sala | Confira se o item ainda está visível e se o dono está conectado. Desligue e religue a sincronização nos dois clientes para solicitar uma nova leitura. |
| Nome correto e menu fora de ordem | Verifique a prioridade de Take, a proteção do grupo e a tecla Shift. Confira também outros plugins que alteram o menu. |
| Dono incorreto ou vários nomes | Separe itens iguais em pisos diferentes e repita o teste com um item por vez. |
| Histórico vazio depois de mudar de mundo | A lista é da sessão. Trocar de mundo, sair da Party, voltar ao login ou desativar o plugin limpa a lista. |

## Dados compartilhados e privacidade

A RuneLite Party informa quem enviou a mensagem. Ao soltar um item, o grupo recebe mundo, coordenadas, andar, ID do item, identificador temporário, duração restante e atualização de remoção. Ao sincronizar, o cliente informa o mundo. A confirmação de coleta inclui o identificador do dono na Party e o do drop. A comparação do inventário é local. O plugin mantém o histórico na memória e não envia capturas de tela. Desative o compartilhamento de drops e de coletas separadamente se quiser apenas consultar o painel.

## Compilar e conferir

Com Gradle 8 e JDK compatível com Java 11, execute `gradle clean test jar`. Abra `build/libs/` para encontrar o JAR. Se faltar a opção de idioma, confira a versão instalada e reinicie o cliente depois de atualizar.

## Referência das opções

### Opções iniciais

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Idioma | English | Idioma do painel e das mensagens. |
| Alterar prioridade de Take | Sim | Desative para manter Take na posição normal em todas as contas, inclusive iron. |
| Proteger itens do grupo | Sim | Coloca Take abaixo de Walk here para itens de outro iron da equipe. |
| Proteger outros itens no iron | Sim | Na conta iron, também reduz a prioridade de itens de outros jogadores no chão. |
| Ignorar com Shift | Sim | Segure Shift para restaurar a prioridade normal de Take. |
| Marcar pisos dos itens | Sim | Contorna os pisos com itens deixados por um iron. |
| Nomes no chão | Sim | Mostra o item e o dono sobre o piso. Nos seus itens aparece só o nome do item. |
| Dono no clique direito | Sim | Mostra o nome do iron no menu do chão. |
| Compartilhar coletas | Sim | Envia suas coletas confirmadas aos membros da Party do RuneLite. |
| Histórico de coletas | Sim | Mostra no painel as coletas dos membros da Party. |
| Compartilhar drops do iron | Sim | Avisa o grupo quando o iron solta ou remove um item rastreado. |
| Sincronizar itens no chão | Sim | Solicita e reenvia itens ativos ao entrar no grupo ou carregar uma sala. |

## Apoie o projeto

[![Buy me a coffee](https://img.shields.io/badge/Buy_me_a_coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=222222)](https://streamlabs.com/loxorion) &nbsp; [Twitch · Loxorion](https://www.twitch.tv/Loxorion) · [Site oficial · Loxorion.com](https://www.loxorion.com)

Obrigado por seguir o canal, se inscrever, dar sub na Twitch e contribuir com o projeto. Cada cafezinho me ajuda a dedicar mais tempo aos testes e aos guias da comunidade.

---

<sub>[Developed by LoxorionIron](https://github.com/Loxorion/Better-Iron-Party)</sub>
