я ненавижу майнкрафт-кристаллы ваши ебаные. пишу блядский манифест: как поносом пользоваться, так ещё и дети (скорее демоны) какие-то нечеловеческие звуки издают за окном в так называемом внешнем мире, в существовании которого я, если честно, уже сомневаюсь. а мог бы сейчас пить пиво, есть кириешки (или вообще шикануть и купить чипсы или божественной шавермы от Ашота), болтать с ИИ-тянками… эх…


вся настройка плагина происходит в crystals.json. разберу его сверху вниз, если смотреть на тот, который по умолчанию — поносик.
```json
"rangs": {
    "D": 5,
    "C": 10,
    "B": 15,
    "A": 20,
    "S": 25,
    "S+": 30 
}
```
в начале идут ранги-ключи ("D", "C", "B" ...) — не обязательно одна буква (просто к слову), а значения — это количество негативных очков, даваемых этим рангом (я блять ещё и не правильно этот кал написал ААААААААААААААААААААААААААа, но как же похуй...). 

!`"rangs"` вообще может не быть — это не обязательно, тогда не будут работать негативные эффекты. 

дальше идут негативные эффекты, которые даются за эти каловые очки гриффиндору. 
```json
"negativeEffects": {
    "10": {
        "attributes": {
            "SCALE": -1,
            "MOVEMENT_SPEED": 2
        },
        "effects": {
            "SLOWNESS": 1
        }
    },
    "20": {
        "attributes": {
            "SCALE": -1
        },
        "effects": {
            "SLOWNESS": 1,
            "HASTE": 1
        }
    }
}
```
ключи ("10", "20") — это значения, после которых идут последствия (если их 10, то активируется только "10", а если 20 — то "10" и "20"). 

!`"negativeEffects"` вообще может не быть — это не обязательно, тогда не будут работать негативные эффекты. 

собственно, внутри — какие будут изменения эффектов и атрибутов
(пример с "10") 
```json
"attributes": {
    "SCALE": -1,
    "MOVEMENT_SPEED": 2
},
"effects": {
    "SLOWNESS": 1
}
```
- `"attributes"` — это список атрибутов, которые нужно изменить (атрибуты смотреть на https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/attribute/Attribute.html) и насколько: на 2 или на -3, как пример: "SCALE": -1 — отнимает 1 у SCALE.

- `"effects"` — это список эффектов, которые будут наложены (смотреть на https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/potion/PotionEffectType.html)  значение — это сила эффекта. 

поля (`"attributes"`, `"effects"`) могут отсутствовать. 



дальше идет список кристаллов 
"crystals": [...]

вот как пример простого кристалла:
```json
{
    "id":   "test_base_crystal",
    "displayName": "тестовый base кристал",
    "lore": "тестовый кал\nебаный картофель",
    "material": "EMERALD",
    "rang": "D",
    "steal": true,
    "itemModel": "w3s:crystals/all_crystals/jump_crystal",
    "pyramid": true
}
```
думаю, поля тут все интуитивно понятны. единственное, уточню: обязательным является только поле `id`, всё остальное может отсутствовать.
поле `steal`, если равно true, позволяет забирать кристалл из меню (по умолчанию `true`). 
поле `pyramid`, если равно true, позволяет устанавливать в 4 слот (кристал расы) (по умолчанию `false`).


также у кристалла может быть поле "reception". 
```json
{
    "id": "test_crystal",
    "displayName": "тестовый кристал",
    "lore": "тестовый кал\nебаный картофель",
    "material": "EMERALD",
    "rang": "D",

    "reception": {
        "type": "mutation",
        "masterCrystal": "test_base_crystal",

        "conditions": [
            {
                "type": "blocks",
                "material": "DIRT",
                "action": "click",
                "count": 1
            }
        ]
    }
}
```
"reception" может быть двух типов: "mutation" и "alchemy" (у одного кристала не может быть двух значений "reception").

для начала рассмотрим `"type": "mutation"`.

у него два поля (не считая "type"), которые обязательны:  
1 — `"masterCrystal": "test_base_crystal"` (кристалл, который держится в левой руке и накапливает действия);  
2 — `"conditions": [...]` — действия, после выполнения которых "masterCrystal" станет этим кристаллом.

переключимся на `"conditions"` — это массив, так что условий может быть сколько угодно. всего их три типа: `"blocks"`, `"walking"`, `"damage"`, `"kill"`. рассмотрим их по порядку.

`"blocks"`:
```json
[
    {
        "type": "blocks",
        "material": "DIRT",
        "action": "click",
        "count": 1
    },
    {
        "type": "blocks",
        "material": "DIRT",
        "action": "placement",
        "count": 1
    },
    {
        "type": "blocks",
        "material": "DIRT",
        "action": "destroy",
        "count": 1
    }
]
```
все поля обязательные. в `"type"` указывается, естественно, `"blocks"`.  
`"material"` — это с каким блоком нужно взаимодействовать (смотреть на https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Material.html).  
`"action"` — действие: click / placement / destroy (названия говорят сами за себя).  
`"count"` — сколько раз это сделать (целое число).


`"walking"`:
```json
{
    "type": "WALKING",
    "distance": 2
},
{
    "type": "WALKING",
    "material": "DIRT",
    "distance": 2
}
```
у `"walking"` поле `"material"` не обязательно: если его нет, считается общее пройденное расстояние; иначе — только по блокам определённого типа.  
`"distance"`, естественно, это пройденное расстояние в блоках.

`"damage"`:
```json
{
    "type": "damage",
    "direction": "e2p",
    "entity": "TNT",
    "damage": 1
},
{
    "type": "damage",
    "direction": "p2e",
    "entity": "FROG",
    "damage": 1
},

{
    "type": "damage",
    "direction": "e2p",
    "damage": 1
},
{
    "type": "damage",
    "direction": "p2e",
    "damage": 1
}
```

у `"damage"` два обязательных поля: `"direction"` и `"damage"`.  
`"direction"` — направление урона: `p2e` (player → entity, игрок бьёт) или `e2p` (entity → player, моб бьёт игрока).  
`"damage"` — количество урона.  

поле `"entity"` необязательно:  
— если `direction` — `p2e`, то это тип существа, которое нужно ударить;  
— если `direction` — `e2p`, то это тип существа, которое ударит игрока.  
(смотри на https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/entity/EntityType.html)

`"kill"`:
```json
{
    "type": "kill",
    "count": 1
},
{
    "type": "kill",
    "entity": "husk",
    "count": 1
}
```
у `"kill"` два обязательных поля: `"type"` и `"count"`.  `"entity"` - необязательно если оно есть то считается по определенному `"entity"` если нет то просто количество убийств.

на всякий случай уточню — эти условия в массиве можно комбинировать как угодно, хоть все вместе.  
и на этом с `reception: mutation` всё.

теперь рассмотрим алхимию: 
```json
"reception": {
    "type": "alchemy",
    "typeOfBoiler": "water",
    "ingredients": {
        "test_base_crystal": 1,
        "test_crystal": 1,
        "REDSTONE": 2
    }
}
```

тут `"type"`: `"alchemy"` и есть необязательное поле `"typeOfBoiler"`, по умолчанию — `water`, ещё можно установить `lava`, `snow`. 

"ingredients" — список ингредиентов и их количество, которые нужно добавить в котёл, чтобы получить кристалл (если кликнуть пустой рукой — кристалл очистится, а также при перезапуске сервера котлы очищаются). 

как ингредиенты здесь используются `id` предметов, которые могут быть кристаллами (их поле `"id"`) или обычными предметами (может вообще не быть кристалла в рецепте). обычные предметы смотреть на https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Material.html .  

на этом с алхимией всё. 

перейдём к эффектам и атрибутам кристаллов (уточню, что кристалл может вообще не иметь таковых или иметь что-то одно). 

вот пример: 
```json
"attributes": {
    "ARMOR": 7,
    "MOVEMENT_SPEED": -1
},
"effects": {
    "SLOWNESS": 1,
    "HASTE": 1    
},
"onClickEffects": {
    "RClick": [
        {
            "HASTE": 1,
            "time": 20 
        }
    ],
    "LClick": [
        {
            "POISON": 1,
            "time": 90 
        }
    ]
},
"onActivationCmds": [
    "say {nick} pupu",
    "say {nick} pupu {nick}"
]
```

- тут `"attributes"` так же, как и в `negativeEffects`, означает, насколько нужно изменить соответствующий атрибут (дублирую ссылку на атрибуты: https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/attribute/Attribute.html).

- `"effects"` — это эффекты зелий и их уровень (https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/potion/PotionEffectType.html).

- `"onClickEffects"` - эффекты которые будут наложены при клики или ударе  по `LivingEntity` 
- `"onActivationCmds"` - команды выплняющиеся при установки кристала (`{nick}` заменяется на ник игрока пользующегося кристалом).

**команды:**

- `/givecrystal <id>` — выдаёт кристалл по id вызвавшему.
- `/reloadcrystals` — перезагружает `crystals.json`. (кал нерабочий)
- `/crystals` — открывает GUI с кристаллами.
- `/clearcrystals` - очистка `/clearcrystals <nick>`
- `/setcrystal` - Использование: `/setcrystal <nick> <crystal_id> <pos>`
- `/removecrystal` - Использование: `/removecrystal <nick> <pos>`
- `/listcrystal` - список кристалов

**полный `crystals.json` для примера:**
```json
{
    "rangs": {
        "D": 5,
        "C": 10,
        "B": 15,
        "A": 20,
        "S": 25,
        "S+": 30
    },
    "negativeEffects": {
        "10": {
            "attributes": {
                "SCALE": -1,
                "MOVEMENT_SPEED": 2
            },
            "effects": {
                "SLOWNESS": 1
            }
        },
        "20": {
            "attributes": {
                "SCALE": -1
            },
            "effects": {
                "SLOWNESS": 1,
                "HASTE": 1
            }
        }
    },
    "crystals": [
        {
            "id":   "test_base_crystal",
            "displayName": "тестовый base кристал",
            "lore": "тестовый кал\nебаный картофель",
            "material": "EMERALD",
            "rang": "D",
            "steal": false
        },
        {
            "id": "test_crystal",
            "displayName": "тестовый кристал",
            "lore": "тестовый кал\nебаный картофель",
            "material": "EMERALD",
            "rang": "D",
            "steal": true,
            
            "reception": {
                "type": "mutation",
                "masterCrystal": "test_base_crystal",

                "conditions": [
                    {
                        "type": "blocks",
                        "material": "DIRT",
                        "action": "click",
                        "count": 1
                    },
                    {
                        "type": "blocks",
                        "material": "DIRT",
                        "action": "placement",
                        "count": 1
                    },
                    {
                        "type": "blocks",
                        "material": "DIRT",
                        "action": "destroy",
                        "count": 1
                    },

                    {
                        "type": "WALKING",
                        "distance": 2
                    },
                    {
                        "type": "WALKING",
                        "material": "DIRT",
                        "distance": 2
                    },

                    {
                        "type": "damage",
                        "direction": "e2p",
                        "entity": "TNT",
                        "damage": 1
                    }
                ]
            },

            "attributes": {
                "ARMOR": 7,
                "MOVEMENT_SPEED": 10
            },
            "effects": {
                "SLOWNESS": 1,
                "HASTE": 1    
            }
        },
        {
            "id":   "test_alchim_crystal",
            "displayName": "тестовый алхикал кристал",
            "lore": "тестовый кал\nебаный картофель",
            "material": "EMERALD",
            "rang": "D",
            "steal": true,

            "reception": {
                "type": "alchemy",
                "typeOfBoiler": "water",
                "ingredients": {
                    "test_base_crystal": 1,
                    "test_crystal": 1,
                    "REDSTONE": 1
                }
            },

            "effects": {
                "HASTE": 1    
            }
        }
    ]
}
```








