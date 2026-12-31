# Better Iron Party

[English](README.md) · [Português](README.pt-BR.md) · [Español](README.es.md)

O Better Iron Party identifica os itens deixados por um Ironman ou Group Ironman. Você pode ver o dono no chão, ajustar a ordem de **Take** e consultar as coletas confirmadas pelo grupo.

![O nome LoxorionIron aparece sobre o Anglerfish no chão e na opção Take do menu.](docs/images/anglerfish.png)

**Exemplo no jogo.** LoxorionIron soltou o Anglerfish. O nome dele aparece sobre o peixe e ao lado de **Take** no menu do botão direito. Na conta iron de um colega com proteção ativa, **Walk here** aparece acima de **Take**.

## Primeiros passos

Com o plugin ativo, escolha **Language / Idioma → Português**. A primeira linha passa a mostrar **Idioma**. Passe o mouse sobre a opção seguinte para ler a dica. A preferência fica salva no perfil.

### Preparar o grupo

1. Cada participante ativa **Party** e **Better Iron Party**. Entrem na mesma RuneLite Party e no mesmo mundo. O grupo formado dentro da raid por si só não transmite os dados.
2. Na engrenagem do Better Iron Party, escolha **Language / Idioma → Português**. O painel e as indicações de dono mudam de idioma. Os nomes dos itens, jogadores e ações do jogo são preservados.
3. Para testar, peça ao iron que use **Drop** em uma pá num piso vazio. Se o iron se chama Alex, ele e os colegas verão `Spade - Ironman: Alex` no chão e `Take Spade [Ironman: Alex]` no clique direito assim que o item estiver visível. A mesma regra vale para comida, poções de Xeric e qualquer outro item rastreado.
4. Clique no crédito no rodapé do painel lateral para abrir o código no GitHub. Passe o mouse sobre o crédito das configurações para consultar o endereço.

### Escolher como pegar itens

Para manter a ordem habitual do menu e ver as marcações, desligue **Alterar prioridade de Take**. As preferências individuais continuam salvas. Para proteger o drop de outro iron, ligue essa opção e **Proteger itens do grupo**. Em uma conta Ironman ou Group Ironman na RuneLite Party, **Take** e o nome do item de outro jogador ficam em cinza abaixo de **Walk here**. Seus itens e contas normais mantêm a prioridade e as cores habituais. Fora da RuneLite Party, o plugin deixa o menu intacto. Com **Ignorar com Shift**, segure Shift antes de abrir o menu para recuperar a prioridade normal temporariamente.

| Opção | Efeito |
| --- | --- |
| Proteger outros itens no iron | Na conta iron, também reduz a prioridade de itens de terceiros que ficaram fora da lista sincronizada. Desative para limitar a proteção aos drops rastreados. |
| Marcar pisos dos itens | Contorna o piso do item. Desative se preferir só os nomes. |
| Nomes no chão | Exibe o item e o nome de quem o soltou, inclusive para o próprio iron. |
| Dono no clique direito | Acrescenta o dono ao alvo de Take no menu. |
| Compartilhar drops do iron | Anuncia ao grupo os drops rastreados do iron e suas remoções. |
| Sincronizar itens no chão | Solicita e reenvia drops ativos ao entrar no grupo ou carregar uma sala. Mantenha ligado nos dois clientes para chegadas tardias. |
| Compartilhar coletas | Envia as coletas confirmadas do jogador normal para a party. |
| Histórico de coletas | Abre o histórico no painel lateral. O botão Limpar histórico apaga a lista local. |

O plugin verifica o ID e o piso do item por até três ticks após **Drop**, inclusive quando o item entra em uma pilha. Se o jogo não indicar dono, o plugin também verifica se o item saiu do espaço selecionado e se a quantidade total diminuiu no inventário. Se dois irons soltarem itens iguais no mesmo piso, os dois nomes aparecem juntos. O plugin não atribui itens a jogadores só por estarem próximos.

### Cheguei depois que o iron soltou o item

Ative **Sincronizar itens no chão** nos dois clientes. Ao entrar na Party ou carregar a sala, aguarde três ticks para o pedido de sincronização. O dono responde com os itens que ainda rastreia no mesmo mundo. Se precisar repetir a consulta, desligue e religue essa opção.

Cada cliente guarda na memória o dono, o mundo, o tile (X, Y e andar), o ID do item e o identificador do drop durante a sessão. A marca permanece sem limite de ticks. Atualize o plugin em todos os clientes para sincronizar as remoções. Mesmo em outra sala, o iron pode reenviar o registro a quem entrar depois. A marca só aparece quando o jogo mostra o item. Quando a última cópia daquele iron sai do piso por coleta ou desaparecimento, o cliente dele avisa o grupo. Se isso acontecer fora de vista, o plugin confere o piso quando o iron voltar. Trocar de mundo ou de Party, sair do jogo ou desligar o plugin encerra o rastreamento.

### Ler o painel lateral

Clique no ícone do frasco dourado. Se Ana pegar dois peixes em ações separadas, o painel mostra o nome dela, o peixe com **×2** e dois horários no relógio local. Se ela também pegar uma poção, o total passa a três coletas e uma jogadora. O painel guarda os últimos 60 eventos. **Limpar histórico** apaga a sua lista local e preserva as marcações do chão e as listas dos colegas.

### Confirmar uma coleta

Quando o iron recupera o próprio item, a coleta fica fora do histórico. Para registrar uma coleta de uma conta normal, o cliente procura um único dono e uma única entrada daquele item no piso. Depois de **Take**, confirma o aumento no inventário e a redução da pilha ou o desaparecimento no chão, com o jogador no piso. A tentativa expira em 20 ticks. Depois da primeira mudança, a segunda precisa chegar até o tick seguinte. Itens iguais misturados, outro clique ou atraso podem impedir a confirmação.

Se a marca sumir, confira o mundo, a party, a visibilidade do item e **Sincronizar itens no chão** nos dois clientes. Se o item aparece e o histórico fica vazio, verifique **Compartilhar coletas** em quem pegou e **Histórico de coletas** em quem consulta. O grupo recebe mensagens de drops e coletas. O histórico serve para coordenar a equipe.

## Teste com duas contas

Use um item barato em um piso vazio. Espere o iron aparecer na lista da Party, selecione **Drop** manualmente e fique no mesmo lugar por três ticks. Na conta normal, confira se Take mantém a cor e a posição habituais. Em outro iron da Party, confira se Take fica cinza abaixo de Walk here. Segure Shift e reabra o menu para testar a prioridade habitual. O dono pode recolher um segundo item para confirmar que o histórico ignora a devolução. Ao trocar de sala, aguarde três ticks para a solicitação de sincronização. O identificador do drop é preservado. Uma pilha de 50 flechas coletada de uma vez gera um registro.

## Quando a coleta não aparece

| Sintoma | Onde conferir |
| --- | --- |
| Some ao mudar de sala | Confira se o item ainda está visível e se o dono está conectado. Desligue e religue a sincronização nos dois clientes para solicitar uma nova leitura. |
| Nome correto e menu fora de ordem | Verifique a prioridade de Take, a proteção do grupo e a tecla Shift. Confira também outros plugins que alteram o menu. |
| Dono incorreto ou vários nomes | Separe itens iguais em pisos diferentes e repita o teste com um item por vez. |
| Histórico vazio depois de mudar de mundo | A lista é da sessão. Trocar de mundo, sair da Party, voltar ao login ou desativar o plugin limpa a lista. |

## Dados compartilhados e privacidade

A RuneLite Party informa quem enviou a mensagem. Ao soltar um item, o grupo recebe mundo, coordenadas, andar, ID do item, identificador de sessão, sinal de sincronização e atualização de remoção. Ao sincronizar, o cliente informa o mundo. A confirmação de coleta inclui o identificador do dono na Party e o do drop. A comparação do inventário é local. O plugin mantém o histórico na memória e não envia capturas de tela. Desative o compartilhamento de drops e de coletas separadamente se quiser apenas consultar o painel.

## Compilar e conferir

Com Gradle 8 e JDK compatível com Java 11, execute `gradle clean test jar`. Abra `build/libs/` para encontrar o JAR. Se faltar a opção de idioma, confira a versão instalada e reinicie o cliente depois de atualizar.

## Referência das opções

### Opções iniciais

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Idioma | English | Idioma do painel e das mensagens. |
| Alterar prioridade de Take | Sim | Desative para manter Take na posição normal em todas as contas, inclusive iron. |
| Proteger itens do grupo | Sim | Na conta iron dentro da Party, deixa Take em cinza abaixo de Walk here nos drops de outro iron. |
| Proteger outros itens no iron | Sim | Na conta iron, também reduz a prioridade de itens de outros jogadores no chão. |
| Ignorar com Shift | Sim | Segure Shift para restaurar a prioridade normal de Take. |
| Marcar pisos dos itens | Sim | Contorna os pisos com itens deixados por um iron. |
| Nomes no chão | Sim | Mostra o item e o nome do iron no chão, inclusive nos seus próprios drops. |
| Dono no clique direito | Sim | Mostra o nome do iron no menu do chão. |
| Compartilhar coletas | Sim | Envia suas coletas confirmadas aos membros da Party do RuneLite. |
| Histórico de coletas | Sim | Mostra no painel as coletas dos membros da Party. |
| Compartilhar drops do iron | Sim | Avisa o grupo quando o iron solta ou remove um item rastreado. |
| Sincronizar itens no chão | Sim | Solicita e reenvia itens ativos ao entrar no grupo ou carregar uma sala. |

## Apoie o projeto

[![Buy me a coffee](https://img.shields.io/badge/Buy_me_a_coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=222222)](https://streamlabs.com/loxorion) &nbsp; [Twitch · Loxorion](https://www.twitch.tv/Loxorion) · [Site oficial · Loxorion.com](https://www.loxorion.com)

Obrigado por seguir o canal, se inscrever, dar sub na Twitch e contribuir com o projeto. Cada cafezinho me ajuda a dedicar mais tempo aos testes e aos guias da comunidade.

---

<sub>[Developed by Loxorion](https://github.com/Loxorion/Better-Iron-Party)</sub>
