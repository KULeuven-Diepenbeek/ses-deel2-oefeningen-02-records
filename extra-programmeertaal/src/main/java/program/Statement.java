package program;

public sealed interface Statement permits Assign, Print, If, While, Sequence {
}
