argus: an attempt to create a simple fraud detection service using some cdc stuff




# TODO

[x] finish setting up the bare minimum infra to see the changes reflect in kafka and clickhouse
[ ] finish setting up elasticsearch
[ ] finish setting up prometheus and grafana for alert insights
[ ] definitely remove the creds inside docker-compose.yml
[ ] finish rules for considering a transaction as fraud(vary for diff users, something like more than 2x of their average last 50 spends or something), not sure what to do with the ml model
[ ] finish writing pipelines for this
[ ] figure out something to store the ml model somewhere and not in the repo
[ ] add auth layers to it


# Future TODO
[ ] create a simple react ui using websockets for realtime dashboard insights if kibana doesn't feel like home
