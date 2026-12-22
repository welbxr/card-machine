# Maquininha de cartões

O dinheiro lúdico e as propriedades de uma partida de Monopoly eletrônico, intermediados por um único celular.

## Language

### Quem participa

**Máquina**:
O celular único que fica na mesa e intermedeia todas as movimentações da Partida.
_Avoid_: Maquininha, terminal, leitor

**Banco**:
A contraparte representada pela própria Máquina, sem Cartão.
_Avoid_: Caixa, banqueiro

**Jogador**:
Uma pessoa que participa de uma Partida, com um nome e um Cartão. São no máximo 6.
_Avoid_: Usuário, conta, cliente

**Cartão**:
Um chip NFC cadastrado no celular com uma das 6 cores, normalmente colado no cartão de plástico original do jogo; um cartão de transporte ou um crachá também servem. Identifica o Jogador e não guarda dinheiro.
_Avoid_: Chip, tag, conta

**Partida**:
Um jogo do início ao fim, com seus Jogadores, Saldos, Propriedades e configurações.
_Avoid_: Jogo, sessão

### Andamento

**Vez**:
O período em que um Jogador conduz a Partida, até que a vez seja passada ao próximo. Rolar de novo por causa de um duplo continua a mesma Vez.
_Avoid_: Turno, rodada, jogada

**Rodada**:
Uma volta completa da mesa, com uma Vez de cada Jogador.
_Avoid_: Turno, vez, ciclo

### Dinheiro

**Saldo**:
O dinheiro lúdico que um Jogador tem na Partida.
_Avoid_: Crédito, conta

**Transação**:
Uma movimentação de dinheiro confirmada na Máquina, entre dois Jogadores ou entre um Jogador e o Banco.
_Avoid_: Operação, lançamento

**Pagador**:
O lado da Transação de onde o dinheiro sai.
_Avoid_: Origem, primeiro cartão

**Recebedor**:
O lado da Transação para onde o dinheiro vai.
_Avoid_: Destino, segundo cartão

**Extrato**:
A lista das Transações da Partida, com os envolvidos e os valores.
_Avoid_: Histórico, log, nota

### Propriedades

**Propriedade**:
Um terreno, transporte ou serviço público do tabuleiro que pode ter um Jogador como dono.
_Avoid_: Bem, título, imóvel

**Proposta**:
Uma oferta do Jogador da vez a outro Jogador para comprar, vender ou trocar uma ou mais Propriedades, com ou sem dinheiro. São no máximo três por Vez.
_Avoid_: Negociação, oferta, trade

**Leilão**:
A disputa, com tempo limitado, por uma Propriedade sem dono que o Jogador da vez decidiu não comprar. É opcional por Partida.
_Avoid_: Deal, lance

**Falência**:
A saída de um Jogador que passa a vez com Saldo negativo ou que desiste da Partida. Suas Propriedades voltam ao Banco sem dono, sem construções e sem hipoteca, e o Saldo some.
_Avoid_: Eliminação, derrota
