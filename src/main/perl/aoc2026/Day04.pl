use Lingua::tlhInganHol::yIghun qw(tera'nganHol);

{
    tlheghvaD <\r?\n> <> yItam!
    tlheghmey tlhegh tIyuv!
} tlheghvaD mungna'vo'Hal yIlaD yInob teHtaHvIS!

{
    De'meywIj <> bIHvaD yInIH tIsIj tInob!
    {
        sizevaD 'oH yInob!
        goodvaD wa' yInob!
        {
            colorvaD De'meyvo' 'oH DIch yInob!
            idxvaD 'oH size tIchel yInob!
            {
                {
                    colorvaD De'meyvo' idx DIch yInob!
                } color <?> rap'a' teHchugh!
                {
                    goodvaD pagh yInob!
                    yInargh!
                } De'meyvo' idx DIch <?> pIm'a' De'meyvo' idx DIch color pIm'a' je teHchugh!
                idxvaD idx size tIchel yInob!
            } idx mach law' De'mey yImob mach puS teHtaHvIS!
        } pagh size wa' tIchelHa' tIchen tIqel!
        {
            size yItatlh!
        } good wa' rap'a' teHchugh!
    } wa' De'mey yImob tIchen tIqel!
} getMinBarcode nab!

####

tevvaD pagh yInob!
fullLinevaD <<>> yInob!
{
    tevvaD tev ( 'oH yIgetMinBarcode ) tIchel yInob!
    fullLinevaD <> fullLine 'oH tImuv yInob!
} tlheghmey tIqel!

<<Part One: >> tev <<\n>> tIghItlh!
<<Part Two: >> ( fullLine yIgetMinBarcode ) <<\n>> tIghItlh!
