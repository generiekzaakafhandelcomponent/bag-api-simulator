package com.bag.controller

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc
class AddressControllerTest(
    @Autowired private val mockMvc: MockMvc
) {

    @ParameterizedTest(name = "postcode={0}, huisnummer={1} -> {2}")
    @CsvSource(
        // 's-Hertogenbosch (0796) scenarios matching the bewoning mock
        "5211MG, 67, 0796010001041621",
        "5223DE, 215, 0796010000313787",
        "5211JV, 1, 0796010000330577",
        "5211SZ, 144, 0796010000340391",
        "5213AL, 76, 0796010000335885",
        "5211GC, 207, 0796010000284349",
        "5243SR, 6, 0796010001025275",
        "5233EK, 12, 0796010000351699",
        "5233EK, 20, 0796010000351715",
        "5241ED, 46, 0796010000287433",
        // postcode normalization
        "5211mg, 67, 0796010001041621",
        // existing fixture still served
        "1017DK, 453, 0599010000208579",
    )
    fun `returns exactly one address with the expected AOI`(
        postcode: String,
        huisnummer: Int,
        expectedAoi: String,
    ) {
        mockMvc.get("/haalcentraal/api/bag/v1/adressen") {
            param("postcode", postcode)
            param("huisnummer", huisnummer.toString())
        }.andExpect {
            status { isOk() }
            jsonPath("$._embedded.adressen.length()") { value(1) }
            jsonPath("$._embedded.adressen[0].adresseerbaarObjectIdentificatie") { value(expectedAoi) }
        }
    }

    @ParameterizedTest(name = "postcode={0}, huisnummer={1}, huisletter={2}, toevoeging={3} -> {4}")
    @CsvSource(
        // F: Vughterstraat 207B; G: Hoff van Hollantlaan 6A-1 (Rosmalen)
        "5211GC, 207, B, , 0796010000284349",
        "5211GC, 207, b, , 0796010000284349",
        "5243SR, 6, A, 1, 0796010001025275",
        "5243SR, 6, A, , 0796010001025275",
    )
    fun `matches huisletter and huisnummertoevoeging exactly`(
        postcode: String,
        huisnummer: Int,
        huisletter: String?,
        huisnummertoevoeging: String?,
        expectedAoi: String,
    ) {
        mockMvc.get("/haalcentraal/api/bag/v1/adressen") {
            param("postcode", postcode)
            param("huisnummer", huisnummer.toString())
            huisletter?.let { param("huisletter", it) }
            huisnummertoevoeging?.let { param("huisnummertoevoeging", it) }
        }.andExpect {
            status { isOk() }
            jsonPath("$._embedded.adressen.length()") { value(1) }
            jsonPath("$._embedded.adressen[0].adresseerbaarObjectIdentificatie") { value(expectedAoi) }
        }
    }

    @ParameterizedTest(name = "postcode={0}, huisnummer={1}, huisletter={2}, toevoeging={3} -> 404")
    @CsvSource(
        // other huisletter / toevoeging than the fixture: no match
        "5211GC, 207, A, ",
        "5243SR, 6, A, 2",
        "5243SR, 6, B, 1",
    )
    fun `returns 404 for a non-matching huisletter or huisnummertoevoeging`(
        postcode: String,
        huisnummer: Int,
        huisletter: String?,
        huisnummertoevoeging: String?,
    ) {
        mockMvc.get("/haalcentraal/api/bag/v1/adressen") {
            param("postcode", postcode)
            param("huisnummer", huisnummer.toString())
            huisletter?.let { param("huisletter", it) }
            huisnummertoevoeging?.let { param("huisnummertoevoeging", it) }
        }.andExpect {
            status { isNotFound() }
        }
    }
}
