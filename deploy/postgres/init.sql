CREATE USER identity WITH PASSWORD 'identity';
CREATE DATABASE identity OWNER identity;

CREATE USER orders WITH PASSWORD 'orders' REPLICATION;
CREATE DATABASE orders OWNER orders;

CREATE USER payments WITH PASSWORD 'payments';
CREATE DATABASE payments OWNER payments;

CREATE USER shipping WITH PASSWORD 'shipping';
CREATE DATABASE shipping OWNER shipping;

CREATE USER promotions WITH PASSWORD 'promotions';
CREATE DATABASE promotions OWNER promotions;

CREATE USER notifications WITH PASSWORD 'notifications';
CREATE DATABASE notifications OWNER notifications;

CREATE USER reviews WITH PASSWORD 'reviews';
CREATE DATABASE reviews OWNER reviews;

CREATE USER carts WITH PASSWORD 'carts';
CREATE DATABASE carts OWNER carts;
