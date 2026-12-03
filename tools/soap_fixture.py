"""Serveur SOAP de démonstration pour les tests, sans dépendances externes.
Ce serveur en mémoire ne remplace pas le backend du cours.
"""
from http.server import BaseHTTPRequestHandler, HTTPServer
from xml.etree import ElementTree as ET
from xml.sax.saxutils import escape

NS = 'http://ws.soapAcount/'
ACCOUNTS = {1: (1250.5, 'COURANT'), 2: (8200.0, 'EPARGNE')}
NEXT_ID = 3

def tag(element):
    return element.tag.rsplit('}', 1)[-1]

class Handler(BaseHTTPRequestHandler):
    def do_POST(self):
        global NEXT_ID
        try:
            root = ET.fromstring(self.rfile.read(int(self.headers['Content-Length'])))
            body = next(e for e in root.iter() if tag(e) == 'Body')
            operation = list(body)[0]
            method = tag(operation)
            args = {tag(e): e.text for e in operation}
            if method == 'getComptes':
                result = ''.join(f'<return><id>{i}</id><solde>{balance}</solde><dateCreation>2026-12-03</dateCreation><type>{kind}</type></return>' for i, (balance, kind) in ACCOUNTS.items())
            elif method == 'createCompte':
                balance, kind = float(args['solde']), args['type']
                if kind not in ('COURANT', 'EPARGNE') or balance < 0:
                    raise ValueError('Compte invalide')
                ACCOUNTS[NEXT_ID] = (balance, kind)
                NEXT_ID += 1
                result = '<return>true</return>'
            elif method == 'deleteCompte':
                deleted = ACCOUNTS.pop(int(args['id']), None) is not None
                result = f'<return>{str(deleted).lower()}</return>'
            else:
                raise ValueError('Opération inconnue')
            response = f'<ns:{method}Response xmlns:ns="{NS}">{result}</ns:{method}Response>'
            status = 200
        except Exception as error:
            response = f'<soap:Fault><faultcode>soap:Client</faultcode><faultstring>{escape(str(error))}</faultstring></soap:Fault>'
            status = 500
        payload = f'<?xml version="1.0"?><soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"><soap:Body>{response}</soap:Body></soap:Envelope>'.encode()
        self.send_response(status)
        self.send_header('Content-Type', 'text/xml; charset=utf-8')
        self.send_header('Content-Length', str(len(payload)))
        self.end_headers()
        self.wfile.write(payload)

if __name__ == '__main__':
    HTTPServer(('0.0.0.0', 8082), Handler).serve_forever()
