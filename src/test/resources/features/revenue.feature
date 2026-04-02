# language: pt
Funcionalidade: Consulta de faturamento

  Cenario: Somar faturamento do setor no dia
    Dado que existe o setor "A" com preco base "10.00" e capacidade 100
    E que existem estadias finalizadas no setor "A" na data "2025-01-01" com valores "10.00,20.00,0.00"
    Quando consulto revenue para data "2025-01-01" e setor "A"
    Entao o status HTTP deve ser 200
    E o amount da resposta revenue deve ser "30.00"
    E a moeda da resposta revenue deve ser "BRL"

  Cenario: Sem registros deve retornar zero
    Dado que existe o setor "A" com preco base "10.00" e capacidade 100
    Quando consulto revenue para data "2025-01-02" e setor "A"
    Entao o status HTTP deve ser 200
    E o amount da resposta revenue deve ser "0.00"
    E a moeda da resposta revenue deve ser "BRL"

