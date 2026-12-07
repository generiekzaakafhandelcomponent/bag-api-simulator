# 🏘️ BAG API Simulator

The **BAG API Simulator** is a lightweight Spring Boot application that mimics the official [BAG Individuele Bevragingen API](https://www.kadaster.nl/zakelijk/producten/adressen-en-gebouwen/bag-api-individuele-bevragingen).
It allows consumers to query test address data using a REST endpoint. No authentication is required.

This simulator is ideal for developers who want to test BAG API integrations without hitting live Kadaster endpoints.

---

## ✨ Features

- ✅ `GET /haalcentraal/api/bag/v1/adressen`
    - Query address data using:
        - `postcode` (required) 
        - `huisnummer` (required)
        - `huisletter` (optional)
        - `huisnummertoevoeging` (optional)
- 🧪 Comes with realistic test address data
- 🐳 Dockerized for fast local or CI usage

---

## 📌 Example Use Case

A frontend or backend integration developer needs to:
- Test a UI that queries the BAG API
- Simulate user scenarios like missing data or edge case addresses
- Run contract tests against predictable test data

This simulator allows such tests to be run **locally or in CI**, without depending on live Kadaster infrastructure.

---

## 🚀 How to Run It

### Option 1: Run Locally

1. Clone the repository:
   ```bash
   git clone https://github.com/generiekzaakafhandelcomponent/bag-api-simulator.git
   cd bag-api-simulator

2. Build and run the Spring Boot app:
   ```bash
   ./gradlew bootRun

3. Call the endpoint with curl or Postman:
      ```bash
      curl "http://localhost:5020/haalcentraal/api/bag/v1/adressen?postcode=1017DK&huisnummer=453"

### Option 2: Run via Docker

Pull and run the prebuilt image from the GitHub Container Registry:
```bash
docker run -p 5020:5020 ghcr.io/generiekzaakafhandelcomponent/bag-api-simulator:latest
   ```

Then test it with:
```bash
curl "http://localhost:5020/haalcentraal/api/bag/v1/adressen?postcode=1017DK&huisnummer=453"
   ```
---

## 🧪 Test addresses

### 's-Hertogenbosch (gemeentecode 0796)

These are **real BAG addresses** (looked up in the public BAG via the PDOK Locatieserver). They match the
's-Hertogenbosch scenarios in the bewoning mock (`ghcr.io/generiekzaakafhandelcomponent/bewoning-mock-simulator`), so
the `adresseerbaarObjectIdentificatie` (AOI) returned here can be passed on to the bewoning mock end-to-end. The
persons living there in the bewoning mock are fictitious.

| Scenario | Address | postcode | huisnummer | AOI |
|---|---|---|---|---|
| A: normal address, 2 residents | Hinthamerstraat 67 | `5211MG` | 67 | `0796010001041621` |
| B: veel-bewoners address | Onderwijsboulevard 215 | `5223DE` | 215 | `0796010000313787` |
| C: address in BAG, no residents | Markt 1 | `5211JV` | 1 | `0796010000330577` |
| D: single person | Orthenstraat 144 | `5211SZ` | 144 | `0796010000340391` |
| E: family with 2 children | Graafseweg 76 | `5213AL` | 76 | `0796010000335885` |
| F: address with huisletter | Vughterstraat 207B | `5211GC` | 207 (huisletter `B`) | `0796010000284349` |
| G: huisletter + toevoeging, Rosmalen | Hoff van Hollantlaan 6A-1 | `5243SR` | 6 (huisletter `A`, toevoeging `1`) | `0796010001025275` |
| H: resident moved in after peildatum | Rompertdreef 12 | `5233EK` | 12 | `0796010000351699` |
| I: second veel-bewoners address | Rompertdreef 20 | `5233EK` | 20 | `0796010000351715` |
| J: resident with geheimhouding | Dorpsstraat 46, Rosmalen | `5241ED` | 46 | `0796010000287433` |

G and J are in woonplaats Rosmalen (`woonplaatsIdentificatie` `1596`), part of gemeente 's-Hertogenbosch; the others
are in woonplaats 's-Hertogenbosch (`1595`). For F and G only the exact address is in the fixtures: a different
huisletter or toevoeging returns 404.

```bash
curl "http://localhost:5020/haalcentraal/api/bag/v1/adressen?postcode=5211MG&huisnummer=67"
```

---

## 📂 Project Structure (key components)

* 	`AddressController.kt` – REST endpoint logic
* 	`AddressService.kt` – Handles address retrieval and matching
* 	`fixtures/address.json` – Static test data used by the simulator

---

## 🧩 Contributions

Want to help simulate more endpoints or improve the address matching logic?
1.	Fork the repo
2.	Create a feature branch
3.	Make your changes
4.	Open a PR describing your enhancement

---

## 🛡 License

This simulator is provided for testing purposes. Not affiliated with or endorsed by Kadaster or HaalCentraal.

---

## 📬 Contact
Have questions or feedback? Open an issue or reach out via email: ayub.abdulkader@ritense.com.
