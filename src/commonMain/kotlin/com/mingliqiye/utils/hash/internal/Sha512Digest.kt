@file:OptIn(ExperimentalUnsignedTypes::class)

package com.mingliqiye.utils.hash.internal

internal class Sha512Digest(initialState: ULongArray, private val outputSize: Int) : Digest {
    private val state = initialState.copyOf()
    private val buffer = ByteArray(0x80)
    private var bufferLength = 0x0
    private var totalBytes = 0x0L

    override fun update(data: ByteArray, offset: Int, length: Int) {
        totalBytes += length.toLong()
        var position = offset
        var remaining = length
        while (remaining > 0x0) {
            val chunk = minOf(0x80 - bufferLength, remaining)
            data.copyInto(buffer, bufferLength, position, position + chunk)
            bufferLength += chunk
            position += chunk
            remaining -= chunk
            if (bufferLength == 0x80) {
                processBlock(buffer)
                bufferLength = 0x0
            }
        }
    }

    override fun finish(): ByteArray {
        val high = totalBytes ushr 0x3D
        val low = totalBytes shl 0x3
        buffer[bufferLength++] = 0x80.toByte()
        if (bufferLength > 0x70) {
            while (bufferLength < 0x80) buffer[bufferLength++] = 0x0
            processBlock(buffer)
            bufferLength = 0x0
        }
        while (bufferLength < 0x70) buffer[bufferLength++] = 0x0
        writeLongBigEndian(buffer, 0x70, high)
        writeLongBigEndian(buffer, 0x78, low)
        processBlock(buffer)
        val result = ByteArray(outputSize)
        var offset = 0x0
        var wordIndex = 0x0
        while (offset < outputSize) {
            val value = state[wordIndex++]
            val count = minOf(0x8, outputSize - offset)
            for (index in 0x0 until count) {
                result[offset + index] = (value shr ((0x7 - index) shl 0x3)).toByte()
            }
            offset += count
        }
        return result
    }

    private fun processBlock(block: ByteArray) {
        val words = ULongArray(0x50)
        for (index in 0x0 until 0x10) {
            words[index] = readLongBigEndian(block, index shl 0x3).toULong()
        }
        for (index in 0x10 until 0x50) {
            val previous = words[index - 0xF]
            val recent = words[index - 0x2]
            val smallSigma0 =
                rotateRight(previous, 0x1) xor rotateRight(previous, 0x8) xor (previous shr 0x7)
            val smallSigma1 =
                rotateRight(recent, 0x13) xor rotateRight(recent, 0x3D) xor (recent shr 0x6)
            words[index] = words[index - 0x10] + smallSigma0 + words[index - 0x7] + smallSigma1
        }
        var a = state[0x0]
        var b = state[0x1]
        var c = state[0x2]
        var d = state[0x3]
        var e = state[0x4]
        var f = state[0x5]
        var g = state[0x6]
        var h = state[0x7]
        for (round in 0x0 until 0x50) {
            val bigSigma1 =
                rotateRight(e, 0xE) xor rotateRight(e, 0x12) xor rotateRight(e, 0x29)
            val choose = (e and f) xor (e.inv() and g)
            val temporary1 = h + bigSigma1 + choose + SHA512_K[round] + words[round]
            val bigSigma0 =
                rotateRight(a, 0x1C) xor rotateRight(a, 0x22) xor rotateRight(a, 0x27)
            val majority = (a and b) xor (a and c) xor (b and c)
            val temporary2 = bigSigma0 + majority
            h = g
            g = f
            f = e
            e = d + temporary1
            d = c
            c = b
            b = a
            a = temporary1 + temporary2
        }
        state[0x0] += a
        state[0x1] += b
        state[0x2] += c
        state[0x3] += d
        state[0x4] += e
        state[0x5] += f
        state[0x6] += g
        state[0x7] += h
    }
}

internal val SHA512_IV = ulongArrayOf(
    0x6A09E667F3BCC908uL,
    0xBB67AE8584CAA73BuL,
    0x3C6EF372FE94F82BuL,
    0xA54FF53A5F1D36F1uL,
    0x510E527FADE682D1uL,
    0x9B05688C2B3E6C1FuL,
    0x1F83D9ABFB41BD6BuL,
    0x5BE0CD19137E2179uL,
)

internal val SHA384_IV = ulongArrayOf(
    0xCBBB9D5DC1059ED8uL,
    0x629A292A367CD507uL,
    0x9159015A3070DD17uL,
    0x152FECD8F70E5939uL,
    0x67332667FFC00B31uL,
    0x8EB44A8768581511uL,
    0xDB0C2E0D64F98FA7uL,
    0x47B5481DBEFA4FA4uL,
)

internal val SHA512_224_IV = ulongArrayOf(
    0x8C3D37C819544DA2uL,
    0x73E1996689DCD4D6uL,
    0x1DFAB7AE32FF9C82uL,
    0x679DD514582F9FCFuL,
    0x0F6D2B697BD44DA8uL,
    0x77E36F7304C48942uL,
    0x3F9D85A86A1D36C8uL,
    0x1112E6AD91D692A1uL,
)

internal val SHA512_256_IV = ulongArrayOf(
    0x22312194FC2BF72CuL,
    0x9F555FA3C84C64C2uL,
    0x2393B86B6F53B151uL,
    0x963877195940EABDuL,
    0x96283EE2A88EFFE3uL,
    0xBE5E1E2553863992uL,
    0x2B0199FC2C85B8AAuL,
    0x0EB72DDC81C52CA2uL,
)

private val SHA512_K = ulongArrayOf(
    0x428A2F98D728AE22uL, 0x7137449123EF65CDuL, 0xB5C0FBCFEC4D3B2FuL, 0xE9B5DBA58189DBBCuL,
    0x3956C25BF348B538uL, 0x59F111F1B605D019uL, 0x923F82A4AF194F9BuL, 0xAB1C5ED5DA6D8118uL,
    0xD807AA98A3030242uL, 0x12835B0145706FBEuL, 0x243185BE4EE4B28CuL, 0x550C7DC3D5FFB4E2uL,
    0x72BE5D74F27B896FuL, 0x80DEB1FE3B1696B1uL, 0x9BDC06A725C71235uL, 0xC19BF174CF692694uL,
    0xE49B69C19EF14AD2uL, 0xEFBE4786384F25E3uL, 0x0FC19DC68B8CD5B5uL, 0x240CA1CC77AC9C65uL,
    0x2DE92C6F592B0275uL, 0x4A7484AA6EA6E483uL, 0x5CB0A9DCBD41FBD4uL, 0x76F988DA831153B5uL,
    0x983E5152EE66DFABuL, 0xA831C66D2DB43210uL, 0xB00327C898FB213FuL, 0xBF597FC7BEEF0EE4uL,
    0xC6E00BF33DA88FC2uL, 0xD5A79147930AA725uL, 0x06CA6351E003826FuL, 0x142929670A0E6E70uL,
    0x27B70A8546D22FFCuL, 0x2E1B21385C26C926uL, 0x4D2C6DFC5AC42AEDuL, 0x53380D139D95B3DFuL,
    0x650A73548BAF63DEuL, 0x766A0ABB3C77B2A8uL, 0x81C2C92E47EDAEE6uL, 0x92722C851482353BuL,
    0xA2BFE8A14CF10364uL, 0xA81A664BBC423001uL, 0xC24B8B70D0F89791uL, 0xC76C51A30654BE30uL,
    0xD192E819D6EF5218uL, 0xD69906245565A910uL, 0xF40E35855771202AuL, 0x106AA07032BBD1B8uL,
    0x19A4C116B8D2D0C8uL, 0x1E376C085141AB53uL, 0x2748774CDF8EEB99uL, 0x34B0BCB5E19B48A8uL,
    0x391C0CB3C5C95A63uL, 0x4ED8AA4AE3418ACBuL, 0x5B9CCA4F7763E373uL, 0x682E6FF3D6B2B8A3uL,
    0x748F82EE5DEFB2FCuL, 0x78A5636F43172F60uL, 0x84C87814A1F0AB72uL, 0x8CC702081A6439ECuL,
    0x90BEFFFA23631E28uL, 0xA4506CEBDE82BDE9uL, 0xBEF9A3F7B2C67915uL, 0xC67178F2E372532BuL,
    0xCA273ECEEA26619CuL, 0xD186B8C721C0C207uL, 0xEADA7DD6CDE0EB1EuL, 0xF57D4F7FEE6ED178uL,
    0x06F067AA72176FBAuL, 0x0A637DC5A2C898A6uL, 0x113F9804BEF90DAEuL, 0x1B710B35131C471BuL,
    0x28DB77F523047D84uL, 0x32CAAB7B40C72493uL, 0x3C9EBE0A15C9BEBCuL, 0x431D67C49C100D4CuL,
    0x4CC5D4BECB3E42B6uL, 0x597F299CFC657E2AuL, 0x5FCB6FAB3AD6FAECuL, 0x6C44198C4A475817uL,
)
