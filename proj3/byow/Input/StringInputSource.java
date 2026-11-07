package byow.Input;

public class StringInputSource implements InputSource {
    private final String _source;
    private int _index;

    public StringInputSource(String s) {
        _source = s;
        _index = 0;
    }

    public int currentIndex() {
        return _index;
    }

    @Override
    public char getNextKey() {
        int index = _index;
        _index += 1;
        return _source.charAt(index);
    }

    @Override
    public boolean possibleNextInput() {
        return _index < _source.length();
    }
}
