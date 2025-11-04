-- Расходы (EXPENSE)
INSERT INTO transaction_entity (amount, currency, category, merchant, transaction_date, source_text, user_id, transaction_type) 
VALUES 
(1500.00, 'RUB', 'FOOD', 'Пятерочка', '2024-01-15T12:00:00Z', 'Покупка в Пятерочке', 1, 'EXPENSE'),
(3500.00, 'RUB', 'TRANSPORT', 'АЗС', '2024-01-16T14:30:00Z', 'Заправка АЗС', 1, 'EXPENSE');

-- Доходы (INCOME)
INSERT INTO transaction_entity (amount, currency, category, merchant, transaction_date, source_text, user_id, transaction_type) 
VALUES 
(50000.00, 'RUB', 'SALARY', 'Т-Банк', '2024-01-25T09:00:00Z', 'Зарплата', 1, 'INCOME');