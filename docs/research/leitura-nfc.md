# Leitura de Cartões NFC no Android

Pesquisa do ticket #4, feita em 21/12/2026. É documental: nada foi testado em aparelho nem com chips reais.

O código citado é do AOSP `android-14.0.0_r1`. O aparelho alvo roda HyperOS, que pode ter alterado a pilha NFC. Por isso, o que vem só do código do AOSP é o comportamento esperado, não garantido.

## Recomendação

1. **Usar reader mode**, com `FLAG_READER_NFC_A | FLAG_READER_SKIP_NDEF_CHECK | FLAG_READER_NO_PLATFORM_SOUNDS`, ligado em `onResume` e desligado em `onPause`. Usar só o UID de `Tag.getId()`, sem abrir conexão com o chip.
2. **Manter uma única Activity** no app, para não haver troca de Activity durante a Partida, e não declarar filtros de intent NFC no manifesto.
3. **Pedir um Cartão de cada vez**: encostar o primeiro, afastar, encostar o segundo. O Android não oferece leitura simultânea confiável.
4. **Tratar repetição pelo UID, no app**. Não usar `NfcAdapter.ignore()`.
5. **Conferir o UID no cadastro**: recusar vazio, recusar 4 bytes começando em `08`, recusar repetido e exigir duas leituras iguais, com o Cartão afastado entre elas.
6. **Isolar o NFC atrás de uma interface** que entrega só o UID, com uma versão falsa para testes e para a compilação de desenvolvimento.

## Reader mode ou foreground dispatch

| | Reader mode | Foreground dispatch |
|---|---|---|
| Entrega | Callback direto, `onTagDiscovered(Tag)` | `PendingIntent` mutável e `onNewIntent` |
| Leitura NDEF antes de entregar | Dá para pular | Sempre tentada |
| Emulação de cartão (Wallet) | Desligada | Continua ligada |
| Som e vibração do sistema | Dá para desligar | Sempre no sucesso |

**Documentado**

- Reader mode limita o controlador a leitura enquanto a Activity está em primeiro plano e desliga a emulação de cartão. `SKIP_NDEF_CHECK` evita a checagem NDEF ([NfcAdapter][adapter]).
- Foreground dispatch exige `PendingIntent` mutável, chamada na thread principal com a Activity em primeiro plano e tratamento em `onNewIntent` ([NFC avançado][advanced]).
- Os dois exigem a permissão `android.permission.NFC` ([NFC básico][basics]).
- `getId()` devolve o identificador obtido na descoberta, sem nova comunicação por rádio ([Tag][tag]).

**No código do AOSP 14**

- Com `SKIP_NDEF_CHECK`, o serviço entrega o chip logo após a descoberta. Sem ela, tenta ler NDEF e, se a leitura e a reconexão falharem, descarta o chip sem avisar o app ([NfcService, linha 2741][svc-msg]). Pular o NDEF é, portanto, mais rápido e tem um ponto de falha a menos.
- O callback chega por Binder, sem passar pela thread principal ([NfcActivityManager, linha 252][act-cb]). O app precisa levar o UID para a thread da interface.
- Se o NFC estiver desligado, `setReaderMode` retorna sem erro para o app, e desligar o NFC apaga o modo já ativo ([NfcService, linha 1538][svc-set]). O app deve checar `isEnabled()`, oferecer `Settings.ACTION_NFC_SETTINGS` e religar o modo ao receber `ACTION_ADAPTER_STATE_CHANGED` com o NFC ligado.

`FLAG_READER_NFC_A` basta para NTAG21x e MIFARE, que são ISO 14443 tipo A. Se algum chip da conferência (#2) for de outro tipo, será preciso somar a flag dele.

## Impedir que outros apps abram

**Com o app em primeiro plano, o reader mode resolve.** No AOSP 14, o serviço chama o callback do app e retorna antes de procurar outro app para o chip ([NfcService, linha 3211][svc-disp]). NFC Tools, NFC Tasks e Wallet não entram na disputa. A emulação de cartão, que a Wallet usa para pagar, também fica desligada ([NfcAdapter][adapter]).

**Fora do primeiro plano, o app não controla nada.** O framework desliga o reader mode quando a Activity pausa ([NfcActivityManager, linha 298][act-pause]), e a entrega normal volta: abre o app que filtra aquele chip, ou um seletor se houver vários ([NFC básico][basics]).

- Inferência: um Cartão encostado durante a troca de app, ou deixado sob o celular ao sair, pode abrir o NFC Tools.
- O Android só procura chips com a tela desbloqueada ([NFC básico][basics]). A Máquina deve manter a tela ligada durante a Partida.
- Declarar filtros NFC no manifesto pioraria: colocaria o nosso app no seletor. Também traria as exigências novas do Android 16 e 17, que tratam de intents NFC ([NFC básico][basics]).
- Se ainda incomodar, o remédio é do usuário: desativar o NFC Tools e o NFC Tasks.

## Dois Cartões, toque repetido e o mesmo Cartão duas vezes

### Dois Cartões juntos

- Os chips têm anticolisão: o leitor pode distinguir e selecionar um de cada vez ([NTAG21x, 1.5][ntag]; [MIFARE Classic EV1, 8.2.2][mfc]).
- A API do Android entrega um `Tag` por callback, sem sinal de "há dois Cartões" ([ReaderCallback][callback]).
- No AOSP 14, várias descobertas simultâneas são tratadas como um único chip com vários protocolos. A pilha seleciona uma após a outra, avisa o serviço uma só vez e usa o UID da primeira ([NfcTag.cpp, linha 533][tag-notify] e [linha 975][tag-uid]; [NativeNfcManager.cpp, linha 240][mgr-disc]).
- Inferência: com dois Cartões juntos, o app recebe um UID, sem ordem previsível, ou nenhum. **Não dá para detectar a situação com segurança.** A proteção é mostrar a cor e o dono lidos e exigir confirmação, como o mapa já prevê.

### O segundo Cartão da Transação

Depois de ler um Cartão, o AOSP fica verificando se ele continua presente, por padrão a cada 125 ms, e só retoma a busca quando ele sai ([NativeNfcTag.java, linha 74][watchdog]; [NfcService, linha 214][svc-delay]). **Enquanto o primeiro Cartão estiver encostado, o segundo não deve ser lido.** A tela precisa dizer "afaste e encoste o outro Cartão".

O intervalo de busca típico é de 100 a 500 ms ([`ignore`][ignore]). Inferência: a troca de Cartões deve levar menos de 1 segundo.

### Toque repetido

- Um Cartão parado deve gerar um só callback. Se o contato oscilar, cada volta gera um `Tag` novo, mesmo sendo o mesmo chip ([Tag][tag]).
- `ignore()` parece feito para isso, mas **não funciona com `SKIP_NDEF_CHECK`** no AOSP 14: nesse caminho o chip é entregue antes do trecho que compara UIDs ([NfcService, linha 2767][svc-skip], contra a [linha 2812][svc-deb]). Como `ignore()` também desconecta o chip, poderia até causar entregas em série.

### Regra proposta

| Leitura | Efeito |
|---|---|
| Primeiro Cartão cadastrado | Entra na Transação |
| O mesmo UID de novo | Nada muda; pode repetir a animação |
| UID diferente, também cadastrado | Entra como a outra ponta |
| Terceiro UID | Ignorado, com aviso |
| UID não cadastrado | Aviso, sem efeito |
| UID da Transação recém-concluída, há menos de 1,5 s | Ignorado, para não abrir outra Transação |

O 1,5 s é um ponto de partida a calibrar, não um valor documentado. Convém contar desde a última leitura daquele UID.

## O UID é estável e único?

**Na maioria dos chips originais, sim.** O Android avisa que a maior parte tem UID estável, que alguns geram um a cada descoberta e que outros não têm nenhum ([Tag][tag]).

| Chip | UID | Serve? |
|---|---|---|
| NTAG213/215/216 | 7 bytes, único, gravado e protegido na produção ([NTAG21x, 8.5.1][ntag]) | Sim |
| MIFARE Ultralight | 7 bytes ([AN10927, tabela 3][an]) | Sim |
| MIFARE Classic EV1 de 7 bytes | Único, em bloco protegido; pode ser configurado uma vez para usar ID aleatório ou não único ([MIFARE Classic EV1, 8.6.1 e 10.1.1][mfc]) | Sim, no padrão de fábrica |
| MIFARE Classic de 4 bytes | Fixo, mas a NXP não garante que seja único ([AN10927, 2.1.2 e 2.1.3][an]) | Sim, se os 6 forem diferentes |
| Chip com ID aleatório: opção em DESFire, Plus e Classic | 4 bytes começando em `08`, muda a cada perda de campo ([AN10927, 2.1.1 e tabela 3][an]) | Não |
| Celular emulando cartão | Deve ser tratado como aleatório ([HCE][hce]) | Não |
| Clones "mágicos" | UID regravável, em versões de Classic, Ultralight e NTAG213 ([Proxmark3][magic]) | Sim, se estável e diferente |

- O UID vem da ativação tipo A ([NfcTag.cpp, linha 975][tag-uid]), não da memória do chip. A inferência é que ele não depende do suporte a `MifareClassic`, que é opcional no Android ([NFC avançado][advanced]).
- UID não é segurança, porque existem clones. Para dinheiro lúdico em volta de uma mesa, isso é aceitável.
- A chance de coincidência entre 6 Cartões originais é desprezível. O risco real é um lote de clones com UIDs iguais, e o cadastro pega esse caso.
- Guardar o UID inteiro, com 4, 7 ou 10 bytes, sem supor tamanho fixo.

## Testar sem o hardware

O emulador do Android Studio não tem NFC ([limitações do emulador][emulator]). O Cuttlefish tem, mas só a partir do Android 15 e com foco em APDUs ([Cuttlefish][cuttlefish]); não compensa aqui.

1. **Regras, sem Android**: a interface de leitura emite só o UID em bytes. Testes comuns de JVM cobrem a tabela acima com um relógio falso.
2. **Ligação com o Android**: o `ShadowNfcAdapter` do Robolectric tem `isInReaderMode()`, `dispatchTagDiscovered(tag)` e `setEnabled()` ([código][robolectric]). Ele não simula rádio, presença nem dois Cartões. O `Tag` precisa ser um mock, pois `createMockTag` é oculto no SDK ([Tag.java, linha 160][mocktag]).
3. **Telas**: na compilação de desenvolvimento, um painel com 6 Cartões falsos, um UID aleatório e um desconhecido. Funciona no emulador.

## O que só se confirma com os chips e o aparelho

- Os 6 UIDs são diferentes e se repetem após afastar o Cartão, reiniciar o NFC e reiniciar o celular.
- O HyperOS respeita o reader mode, sem abrir NFC Tools, NFC Tasks ou Wallet.
- O que chega com dois Cartões juntos, em várias posições.
- O segundo Cartão realmente só é lido depois que o primeiro sai, e quanto tempo a troca leva.
- Quantos callbacks um toque comum gera, para calibrar o 1,5 s.
- Onde fica a antena, a que distância ela lê e se capa, mesa ou objetos de metal atrapalham.

[adapter]: https://developer.android.com/reference/android/nfc/NfcAdapter#enableReaderMode(android.app.Activity,%20android.nfc.NfcAdapter.ReaderCallback,%20int,%20android.os.Bundle)
[ignore]: https://developer.android.com/reference/android/nfc/NfcAdapter#ignore(android.nfc.Tag,%20int,%20android.nfc.NfcAdapter.OnTagRemovedListener,%20android.os.Handler)
[callback]: https://developer.android.com/reference/android/nfc/NfcAdapter.ReaderCallback
[advanced]: https://developer.android.com/develop/connectivity/nfc/advanced-nfc
[basics]: https://developer.android.com/develop/connectivity/nfc/nfc
[tag]: https://developer.android.com/reference/android/nfc/Tag
[hce]: https://developer.android.com/develop/connectivity/nfc/hce
[emulator]: https://developer.android.com/studio/run/advanced-emulator-usage#limitations
[cuttlefish]: https://source.android.com/docs/devices/cuttlefish/nfc
[svc-delay]: https://android.googlesource.com/platform/packages/apps/Nfc/+/refs/tags/android-14.0.0_r1/src/com/android/nfc/NfcService.java#214
[svc-set]: https://android.googlesource.com/platform/packages/apps/Nfc/+/refs/tags/android-14.0.0_r1/src/com/android/nfc/NfcService.java#1538
[svc-msg]: https://android.googlesource.com/platform/packages/apps/Nfc/+/refs/tags/android-14.0.0_r1/src/com/android/nfc/NfcService.java#2741
[svc-skip]: https://android.googlesource.com/platform/packages/apps/Nfc/+/refs/tags/android-14.0.0_r1/src/com/android/nfc/NfcService.java#2767
[svc-deb]: https://android.googlesource.com/platform/packages/apps/Nfc/+/refs/tags/android-14.0.0_r1/src/com/android/nfc/NfcService.java#2812
[svc-disp]: https://android.googlesource.com/platform/packages/apps/Nfc/+/refs/tags/android-14.0.0_r1/src/com/android/nfc/NfcService.java#3211
[watchdog]: https://android.googlesource.com/platform/packages/apps/Nfc/+/refs/tags/android-14.0.0_r1/nci/src/com/android/nfc/dhimpl/NativeNfcTag.java#74
[tag-notify]: https://android.googlesource.com/platform/packages/apps/Nfc/+/refs/tags/android-14.0.0_r1/nci/jni/NfcTag.cpp#533
[tag-uid]: https://android.googlesource.com/platform/packages/apps/Nfc/+/refs/tags/android-14.0.0_r1/nci/jni/NfcTag.cpp#975
[mgr-disc]: https://android.googlesource.com/platform/packages/apps/Nfc/+/refs/tags/android-14.0.0_r1/nci/jni/NativeNfcManager.cpp#240
[act-cb]: https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-14.0.0_r1/core/java/android/nfc/NfcActivityManager.java#252
[act-pause]: https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-14.0.0_r1/core/java/android/nfc/NfcActivityManager.java#298
[mocktag]: https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-14.0.0_r1/core/java/android/nfc/Tag.java#160
[ntag]: https://nxp.com/docs/en/data-sheet/NTAG213_215_216.pdf
[mfc]: https://www.nxp.com/docs/en/data-sheet/MF1S70YYX_V1.pdf
[an]: https://www.nxp.jp/docs/en/application-note/AN10927.pdf
[magic]: https://github.com/RfidResearchGroup/proxmark3/blob/master/doc/magic_cards_notes.md
[robolectric]: https://github.com/robolectric/robolectric/blob/robolectric-4.16/shadows/framework/src/main/java/org/robolectric/shadows/ShadowNfcAdapter.java
