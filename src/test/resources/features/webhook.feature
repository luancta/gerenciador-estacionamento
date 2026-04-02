# language: pt
Funcionalidade: Webhook do estacionamento

  Cenario: Fluxo completo ENTRY PARKED EXIT
    Dado que existe o setor "A" com preco base "10.00" e capacidade 100
    E que existe uma vaga no setor "A" com lat "-23.561000" e lng "-46.655000"
    Quando envio evento webhook ENTRY para placa "ABC1234" em "2026-03-28T10:00:00Z"
    E envio evento webhook PARKED para placa "ABC1234" com lat "-23.561000" e lng "-46.655000"
    E envio evento webhook EXIT para placa "ABC1234" em "2026-03-28T11:31:00Z"
    Entao o status HTTP deve ser 200
    E o evento da resposta webhook deve ser "EXIT"
    E o valor final da resposta webhook deve ser "18.00"

  Cenario: ENTRY fora do horario de funcionamento deve retornar conflito
    Dado que existe o setor "A" com preco base "10.00" e capacidade 100
    Quando envio evento webhook ENTRY para placa "NIGHT01" em "2026-03-28T22:00:00Z" no setor "A"
    Entao o status HTTP deve ser 409
    E a mensagem da resposta webhook deve conter "Garage is closed"

  Cenario: EXIT com pernoite deve cobrar taxa fixa e apenas horas operacionais
    Dado que existe o setor "A" com preco base "10.00" e capacidade 100
    E que existe uma vaga no setor "A" com lat "-23.561000" e lng "-46.655000"
    Quando envio evento webhook ENTRY para placa "OVR0001" em "2026-03-28T21:00:00Z"
    E envio evento webhook PARKED para placa "OVR0001" com lat "-23.561000" e lng "-46.655000"
    E envio evento webhook EXIT para placa "OVR0001" em "2026-03-29T09:01:00Z"
    Entao o status HTTP deve ser 200
    E o evento da resposta webhook deve ser "EXIT"
    E o valor final da resposta webhook deve ser "107.00"

  Cenario: EXIT acima do limite de permanencia deve cobrar multa fixa e o total de horas da estadia
    Dado que existe o setor "A" com preco base "10.00" e capacidade 100
    E que existe uma vaga no setor "A" com lat "-23.561000" e lng "-46.655000"
    Quando envio evento webhook ENTRY para placa "LIMITBDD" em "2026-03-28T10:00:00Z"
    E envio evento webhook PARKED para placa "LIMITBDD" com lat "-23.561000" e lng "-46.655000"
    E envio evento webhook EXIT para placa "LIMITBDD" em "2026-03-29T11:00:00Z"
    Entao o status HTTP deve ser 200
    E o evento da resposta webhook deve ser "EXIT"
    E o valor final da resposta webhook deve ser "520.00"

  Cenario: EXIT sem estadia ativa deve ser ignorado
    Quando envio evento webhook EXIT para placa "TEST001" em "2025-01-01T10:25:00Z"
    Entao o status HTTP deve ser 200
    E a mensagem da resposta webhook deve conter "EXIT event ignored"

  Cenario: PARKED sem coordenadas deve retornar erro de validacao
    Quando envio evento webhook PARKED sem coordenadas para placa "NOPARK001"
    Entao o status HTTP deve ser 400
    E a mensagem da resposta webhook deve conter "lat is required"

  Cenario: PARKED com vaga inexistente deve retornar not found
    Quando envio evento webhook ENTRY para placa "NOSPOT01" em "2026-03-28T10:00:00Z"
    E envio evento webhook PARKED para placa "NOSPOT01" com lat "-23.999999" e lng "-46.999999"
    Entao o status HTTP deve ser 404
    E a mensagem da resposta webhook deve conter "Spot not found"

  Cenario: PARKED em setor com ocupacao de 100 por cento deve retornar conflito
    Dado que existe o setor "B" com preco base "10.00" e capacidade 1
    E que existe uma vaga no setor "B" com lat "-23.560000" e lng "-46.650000"
    E que existem 1 estadias ativas no setor "B"
    Quando envio evento webhook ENTRY para placa "FULL001" em "2026-03-28T10:00:00Z"
    E envio evento webhook PARKED para placa "FULL001" com lat "-23.560000" e lng "-46.650000"
    Entao o status HTTP deve ser 409
    E a mensagem da resposta webhook deve conter "Sector B is closed"

  Cenario: ENTRY sem license_plate valido deve retornar bad request
    Quando envio evento webhook ENTRY para placa "" em "2026-03-28T10:00:00Z"
    Entao o status HTTP deve ser 400

  Cenario: PARKED com coordenadas ambiguas deve retornar bad request
    Dado que existe o setor "A" com preco base "10.00" e capacidade 100
    E que existe o setor "C" com preco base "11.00" e capacidade 100
    E que existe uma vaga no setor "A" com lat "-23.500000" e lng "-46.600000"
    E que existe uma vaga no setor "C" com lat "-23.500000" e lng "-46.600000"
    Quando envio evento webhook ENTRY para placa "AMB001" em "2026-03-28T10:00:00Z"
    E envio evento webhook PARKED para placa "AMB001" com lat "-23.500000" e lng "-46.600000"
    Entao o status HTTP deve ser 400
    E a mensagem da resposta webhook deve conter "Ambiguous spot coordinates"

  Cenario: EXIT com horario anterior ao ENTRY deve retornar bad request
    Quando envio evento webhook ENTRY para placa "TIME001" em "2026-03-28T10:00:00Z"
    E envio evento webhook EXIT para placa "TIME001" em "2026-03-28T09:59:00Z"
    Entao o status HTTP deve ser 400
    E a mensagem da resposta webhook deve conter "exitTime must be greater than or equal to entryAt"

