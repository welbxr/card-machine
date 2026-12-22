# A Partida é guardada como uma sequência de ações

Cada ação confirmada (Transação, compra, Leilão, casas, hipoteca, Proposta aceita, passar a vez) é anotada em ordem, e o estado da Partida (Saldos, donos, casas, hipotecas, Vez) é calculado repassando essa lista do início. O Extrato sai da mesma lista, e desfazer não apaga nada: marca a ação como desfeita, que é como a linha riscada do Extrato aparece ([#12](https://github.com/welbxr/android-card-machine-board/issues/12), [#14](https://github.com/welbxr/android-card-machine-board/issues/14)). Guardar só o estado atual exigiria manter à parte o Extrato e uma cópia do estado anterior para o desfazer, e um travamento entre as duas gravações deixaria os Saldos e o Extrato discordando.

## Consequences

- A lista fica num arquivo JSON no armazenamento interno, regravado inteiro e de forma atômica a cada ação confirmada; uma Partida tem algumas centenas de ações, então não há banco de dados.
- O arquivo leva um número de versão, e o app precisa ler para sempre as versões antigas: mudar uma ação já publicada exige migrar na leitura, ou uma atualização perde a Partida salva.
- As regras que calculam o estado vivem no módulo `rules`, em Kotlin puro, e um mesmo arquivo de ações tem de dar sempre o mesmo resultado.
