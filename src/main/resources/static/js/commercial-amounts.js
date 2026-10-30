(() => {
    // Decimal arithmetic mirrors BigDecimal HALF_UP for non-negative line amounts.
    const decimal = value => {
        const text = String(value ?? '').trim();
        if (text.length > 32 || !/^[0-9]+(?:\.[0-9]+)?$/.test(text)) return [0n, 1n];
        const [whole, fraction = ''] = text.split('.');
        return [BigInt(whole + fraction), 10n ** BigInt(fraction.length)];
    };
    window.commercialAmounts = {
        lineCents(quantity, price) {
            const [q, qs] = decimal(quantity), [p, ps] = decimal(price);
            const denominator = qs * ps, numerator = q * p * 100n;
            return Number((numerator * 2n + denominator) / (2n * denominator));
        },
        format(cents) { return (cents / 100).toFixed(2); }
    };
})();
