from evaluation.compare_variants import parse_args


def test_variant_cli_requires_confirmation_and_sets_expected_output() -> None:
    try:
        parse_args(["decoding"])
    except SystemExit as error:
        assert error.code == 2
    else:
        raise AssertionError("Expected --confirm-live-run validation.")

    args = parse_args(["decoding", "--confirm-live-run"])
    assert args.output.name == "decoding_comparison.csv"
