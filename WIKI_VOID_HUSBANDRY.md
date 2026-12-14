# Wiki do Void Husbandry (Estilo Society: Sunlit Valley)

## 1. Configuracoes na pasta `config/voidhusbandry-common.toml`
- `[machines] -> mayonnaiseMachineDays`: dias sazonais (*Serene Seasons*) para processar itens na maquina.
- `[animals] -> animalProduceCooldownDays`: dias sazonais de recarga apos ordenha ou tosquia.

## 2. Atributos do Animal (HUD)
- **Affection (`0` a `1000`)**: `100` pontos = `1` coracao (`0/10`). Carinho diario (`+15`), racoes (`+15` / `+25` / `+35`), Colar da Amizade (`+50`).
- **Mood (`0` a `255`)**: `< 120` Estressado, `120-199` Contente, `>= 200` Radiante. Alimentar e dar carinho sobem; passar o dia com fome faz cair.
- **Carinho / Racao**: reseta na virada de dia do *Serene Seasons*.
- **Cooldown**: dias restantes ate poder ordenhar/tosquiar novamente.
- **Dia Sazonal**: dia acumulado do *Serene Seasons*.

## 3. Integracao Direta: `naturalist:duck` e `naturalist:ostrich`
- **`naturalist:duck`**: quando alimentado e com `affection >= 500` e `mood >= 120`, gera `voidhusbandry:large_duck_egg` na virada de dia sazonal (respeitando multiplicador do `animal_cracker` e qualidade pelo `QualityFoodHelper`).
- **`naturalist:ostrich`**: quando alimentado e com `affection >= 500` e `mood >= 120`, gera `voidhusbandry:ostrich_egg` na virada de dia sazonal (tambem respeitando multiplicador e qualidade).
- **Como manter sem conflito com o Naturalist**: deixe o *Naturalist* cuidar de spawns naturais e mecânicas nativas dele (como ovos/chocar no mundo e comportamento natural de savana), enquanto o `voidhusbandry` adiciona a camada de afeição, humor, cooldown sazonal e drops integrados à qualidade/economia.
