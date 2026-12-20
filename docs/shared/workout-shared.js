(function (factory) {
  if (typeof define === 'function' && define.amd)
    define(['exports', './kotlin-kotlin-stdlib.js', './kotlinx-serialization-kotlinx-serialization-json.js', './kotlinx-serialization-kotlinx-serialization-core.js'], factory);
  else if (typeof exports === 'object')
    factory(module.exports, require('./kotlin-kotlin-stdlib.js'), require('./kotlinx-serialization-kotlinx-serialization-json.js'), require('./kotlinx-serialization-kotlinx-serialization-core.js'));
  else {
    if (typeof globalThis['kotlin-kotlin-stdlib'] === 'undefined') {
      throw new Error("Error loading module 'workout:shared'. Its dependency 'kotlin-kotlin-stdlib' was not found. Please, check whether 'kotlin-kotlin-stdlib' is loaded prior to 'workout:shared'.");
    }
    if (typeof globalThis['kotlinx-serialization-kotlinx-serialization-json'] === 'undefined') {
      throw new Error("Error loading module 'workout:shared'. Its dependency 'kotlinx-serialization-kotlinx-serialization-json' was not found. Please, check whether 'kotlinx-serialization-kotlinx-serialization-json' is loaded prior to 'workout:shared'.");
    }
    if (typeof globalThis['kotlinx-serialization-kotlinx-serialization-core'] === 'undefined') {
      throw new Error("Error loading module 'workout:shared'. Its dependency 'kotlinx-serialization-kotlinx-serialization-core' was not found. Please, check whether 'kotlinx-serialization-kotlinx-serialization-core' is loaded prior to 'workout:shared'.");
    }
    globalThis['workout:shared'] = factory(typeof globalThis['workout:shared'] === 'undefined' ? {} : globalThis['workout:shared'], globalThis['kotlin-kotlin-stdlib'], globalThis['kotlinx-serialization-kotlinx-serialization-json'], globalThis['kotlinx-serialization-kotlinx-serialization-core']);
  }
}(function (_, kotlin_kotlin, kotlin_org_jetbrains_kotlinx_kotlinx_serialization_json, kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core) {
  'use strict';
  //region block: imports
  var imul = Math.imul;
  var Unit$instance = kotlin_kotlin.$_$.n2;
  var staticInitializationFailureWithClassName = kotlin_kotlin.$_$.d8;
  var staticInitializationFailure = kotlin_kotlin.$_$.a6;
  var Enum = kotlin_kotlin.$_$.x9;
  var protoOf = kotlin_kotlin.$_$.c8;
  var initMetadataForClass = kotlin_kotlin.$_$.i7;
  var VOID = kotlin_kotlin.$_$.b;
  var getStringHashCode = kotlin_kotlin.$_$.g7;
  var Exception = kotlin_kotlin.$_$.y9;
  var Exception$Exception_init_$Init$ = kotlin_kotlin.$_$.f3;
  var captureStack = kotlin_kotlin.$_$.v6;
  var Json$Default$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_json.$_$.a;
  var SerializationException = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.j2;
  var JsonObject = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_json.$_$.b;
  var JsonPrimitive = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_json.$_$.c;
  var get_intOrNull = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_json.$_$.e;
  var getKClass = kotlin_kotlin.$_$.o8;
  var arrayOf = kotlin_kotlin.$_$.oa;
  var createKType = kotlin_kotlin.$_$.m8;
  var serializer = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.n2;
  var THROW_CCE = kotlin_kotlin.$_$.da;
  var KSerializer = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.g2;
  var isInterface = kotlin_kotlin.$_$.v7;
  var Json = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_json.$_$.d;
  var initMetadataForObject = kotlin_kotlin.$_$.n7;
  var collectionSizeOrDefault = kotlin_kotlin.$_$.e4;
  var ArrayList$ArrayList_init_$Create$ = kotlin_kotlin.$_$.o2;
  var listOf = kotlin_kotlin.$_$.g5;
  var throwNoWhenBranchMatchedException = kotlin_kotlin.$_$.b6;
  var initMetadataForCompanion = kotlin_kotlin.$_$.j7;
  var PluginGeneratedSerialDescriptor = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.w1;
  var StringSerializer$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.l;
  var ensureNotNull = kotlin_kotlin.$_$.ra;
  var UnknownFieldException$UnknownFieldException_init_$Create$ = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.q;
  var get_nullable = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.t;
  var typeParametersSerializers = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.s1;
  var GeneratedSerializer = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.t1;
  var throwMissingFieldException = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.b2;
  var objectCreate = kotlin_kotlin.$_$.b8;
  var ArrayListSerializer = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.q1;
  var LazyThreadSafetyMode$PUBLICATION$getInstance = kotlin_kotlin.$_$.u1;
  var lazy = kotlin_kotlin.$_$.va;
  var toString = kotlin_kotlin.$_$.f8;
  var hashCode = kotlin_kotlin.$_$.h7;
  var equals = kotlin_kotlin.$_$.d7;
  var emptyList = kotlin_kotlin.$_$.u4;
  var BooleanSerializer$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.i;
  var getBooleanHashCode = kotlin_kotlin.$_$.e7;
  var SerializableWith = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.i2;
  var Long = kotlin_kotlin.$_$.aa;
  var IntSerializer$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.j;
  var LongSerializer$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.k;
  var toString_0 = kotlin_kotlin.$_$.za;
  var equalsLong = kotlin_kotlin.$_$.i6;
  var createSimpleEnumSerializer = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.y1;
  var SerializerFactory = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.x1;
  var ArrayList$ArrayList_init_$Create$_0 = kotlin_kotlin.$_$.p2;
  var compare = kotlin_kotlin.$_$.e6;
  var mapCapacity = kotlin_kotlin.$_$.h5;
  var coerceAtLeast = kotlin_kotlin.$_$.h8;
  var LinkedHashMap$LinkedHashMap_init_$Create$ = kotlin_kotlin.$_$.x2;
  var toSet = kotlin_kotlin.$_$.t5;
  var addAll = kotlin_kotlin.$_$.a4;
  var distinct = kotlin_kotlin.$_$.s4;
  var plus = kotlin_kotlin.$_$.j5;
  var isBlank = kotlin_kotlin.$_$.w8;
  var checkIndexOverflow = kotlin_kotlin.$_$.d4;
  var Collection = kotlin_kotlin.$_$.n3;
  var checkCountOverflow = kotlin_kotlin.$_$.c4;
  var LinkedHashMap$LinkedHashMap_init_$Create$_0 = kotlin_kotlin.$_$.y2;
  var sortedWith = kotlin_kotlin.$_$.n5;
  var getOrNull = kotlin_kotlin.$_$.w4;
  var eachCount = kotlin_kotlin.$_$.t4;
  var FunctionAdapter = kotlin_kotlin.$_$.s6;
  var Comparator = kotlin_kotlin.$_$.u9;
  var compareValues = kotlin_kotlin.$_$.w5;
  //endregion
  //region block: pre-declaration
  initMetadataForClass(ProblemCode, 'ProblemCode', VOID, Enum);
  initMetadataForClass(ProgramProblem, 'ProgramProblem');
  initMetadataForClass(ProgramFormatException, 'ProgramFormatException', VOID, Exception);
  initMetadataForObject(ProgramDocumentCodec, 'ProgramDocumentCodec');
  initMetadataForCompanion(ProblemOut$Companion);
  initMetadataForObject(ProblemOut$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(ProblemOut, 'ProblemOut', VOID, VOID, VOID, VOID, VOID, {0: ProblemOut$$serializer$getInstance});
  initMetadataForCompanion(ChangeOut$Companion);
  initMetadataForObject(ChangeOut$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(ChangeOut, 'ChangeOut', VOID, VOID, VOID, VOID, VOID, {0: ChangeOut$$serializer$getInstance});
  initMetadataForCompanion(WarningOut$Companion);
  initMetadataForObject(WarningOut$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(WarningOut, 'WarningOut', VOID, VOID, VOID, VOID, VOID, {0: WarningOut$$serializer$getInstance});
  initMetadataForCompanion(ValidateOut$Companion);
  initMetadataForObject(ValidateOut$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(ValidateOut, 'ValidateOut', VOID, VOID, VOID, VOID, VOID, {0: ValidateOut$$serializer$getInstance});
  initMetadataForCompanion(PlanOut$Companion);
  initMetadataForObject(PlanOut$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(PlanOut, 'PlanOut', VOID, VOID, VOID, VOID, VOID, {0: PlanOut$$serializer$getInstance});
  initMetadataForCompanion(ProgramDocument$Companion);
  initMetadataForObject(ProgramDocument$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(ProgramDocument, 'ProgramDocument', VOID, VOID, VOID, VOID, VOID, {0: ProgramDocument$$serializer$getInstance});
  initMetadataForObject(EditMarker$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(EditMarker, 'EditMarker', VOID, VOID, VOID, VOID, VOID, {0: EditMarker$$serializer$getInstance});
  initMetadataForCompanion(ProgramDto$Companion);
  initMetadataForObject(ProgramDto$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(ProgramDto, 'ProgramDto', VOID, VOID, VOID, VOID, VOID, {0: ProgramDto$$serializer$getInstance});
  initMetadataForCompanion(ProgramKind$Companion, VOID, [SerializerFactory]);
  initMetadataForClass(ProgramKind, 'ProgramKind', VOID, Enum, VOID, VOID, VOID, {0: ProgramKind$Companion$getInstance});
  initMetadataForCompanion(ProgramSlotDto$Companion);
  initMetadataForObject(ProgramSlotDto$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(ProgramSlotDto, 'ProgramSlotDto', VOID, VOID, VOID, VOID, VOID, {0: ProgramSlotDto$$serializer$getInstance});
  initMetadataForObject(TemplateDto$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(TemplateDto, 'TemplateDto', VOID, VOID, VOID, VOID, VOID, {0: TemplateDto$$serializer$getInstance});
  initMetadataForObject(TemplateExerciseDto$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(TemplateExerciseDto, 'TemplateExerciseDto', VOID, VOID, VOID, VOID, VOID, {0: TemplateExerciseDto$$serializer$getInstance});
  initMetadataForCompanion(TemplateSetDto$Companion);
  initMetadataForObject(TemplateSetDto$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(TemplateSetDto, 'TemplateSetDto', VOID, VOID, VOID, VOID, VOID, {0: TemplateSetDto$$serializer$getInstance});
  initMetadataForCompanion(ExerciseDto$Companion);
  initMetadataForObject(ExerciseDto$$serializer, '$serializer', VOID, VOID, [GeneratedSerializer]);
  initMetadataForClass(ExerciseDto, 'ExerciseDto', VOID, VOID, VOID, VOID, VOID, {0: ExerciseDto$$serializer$getInstance});
  initMetadataForCompanion(Weekday$Companion, VOID, [SerializerFactory]);
  initMetadataForClass(Weekday, 'Weekday', VOID, Enum, VOID, VOID, VOID, {0: Weekday$Companion$getInstance});
  initMetadataForCompanion(ProgramSetRole$Companion, VOID, [SerializerFactory]);
  initMetadataForClass(ProgramSetRole, 'ProgramSetRole', VOID, Enum, VOID, VOID, VOID, {0: ProgramSetRole$Companion$getInstance});
  initMetadataForClass(ChangeKind, 'ChangeKind', VOID, Enum);
  initMetadataForClass(Change, 'Change');
  initMetadataForClass(WarningCode, 'WarningCode', VOID, Enum);
  initMetadataForClass(PlanWarning, 'PlanWarning');
  initMetadataForClass(PlanResult$Ready, 'Ready');
  initMetadataForClass(PlanResult$Refused, 'Refused');
  initMetadataForClass(Refusal, 'Refusal');
  initMetadataForClass(sam$kotlin_Comparator$0, 'sam$kotlin_Comparator$0', VOID, VOID, [Comparator, FunctionAdapter]);
  initMetadataForClass(duplicates$$inlined$groupingBy$1);
  //endregion
  var ProblemCode$static_init_state;
  function ProblemCode$static_init() {
    var state = ProblemCode$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ProblemCode);
    }
    ProblemCode$static_init_state = 0;
    try {
      ProblemCode$MALFORMED$instance = new ProblemCode('MALFORMED', 0);
      ProblemCode$MISSING_VERSION$instance = new ProblemCode('MISSING_VERSION', 1);
      ProblemCode$NEWER_VERSION$instance = new ProblemCode('NEWER_VERSION', 2);
      ProblemCode$OLDER_VERSION$instance = new ProblemCode('OLDER_VERSION', 3);
      ProblemCode$NO_EDIT_MARKER$instance = new ProblemCode('NO_EDIT_MARKER', 4);
      ProblemCode$STALE_BASE$instance = new ProblemCode('STALE_BASE', 5);
      ProblemCode$PROGRAM_MISMATCH$instance = new ProblemCode('PROGRAM_MISMATCH', 6);
      ProblemCode$PROGRAM_MISSING$instance = new ProblemCode('PROGRAM_MISSING', 7);
      ProblemCode$DUPLICATE_ID$instance = new ProblemCode('DUPLICATE_ID', 8);
      ProblemCode$DANGLING_SLOT_TEMPLATE$instance = new ProblemCode('DANGLING_SLOT_TEMPLATE', 9);
      ProblemCode$INVALID_PHASE$instance = new ProblemCode('INVALID_PHASE', 10);
      ProblemCode$DANGLING_TEMPLATE_EXERCISE$instance = new ProblemCode('DANGLING_TEMPLATE_EXERCISE', 11);
      ProblemCode$DANGLING_SET$instance = new ProblemCode('DANGLING_SET', 12);
      ProblemCode$DANGLING_EXERCISE$instance = new ProblemCode('DANGLING_EXERCISE', 13);
      ProblemCode$EMPTY_NAME$instance = new ProblemCode('EMPTY_NAME', 14);
      ProblemCode$INVALID_POSITION$instance = new ProblemCode('INVALID_POSITION', 15);
      ProblemCode$INVALID_SET_INDEX$instance = new ProblemCode('INVALID_SET_INDEX', 16);
      ProblemCode$INVALID_REPS$instance = new ProblemCode('INVALID_REPS', 17);
      ProblemCode$INVALID_HOLD$instance = new ProblemCode('INVALID_HOLD', 18);
      ProblemCode$COUNTED_AND_HELD$instance = new ProblemCode('COUNTED_AND_HELD', 19);
      ProblemCode$INVALID_LOAD$instance = new ProblemCode('INVALID_LOAD', 20);
      ProblemCode$INVALID_RPE$instance = new ProblemCode('INVALID_RPE', 21);
      ProblemCode$INVALID_REST$instance = new ProblemCode('INVALID_REST', 22);
      ProblemCode$RUNG_WITHOUT_ANCHOR$instance = new ProblemCode('RUNG_WITHOUT_ANCHOR', 23);
      ProblemCode$RUNG_UNDER_WARMUP$instance = new ProblemCode('RUNG_UNDER_WARMUP', 24);
      ProblemCode$RUNG_WITHOUT_VALUE$instance = new ProblemCode('RUNG_WITHOUT_VALUE', 25);
      ProblemCode$RUN_MIXES_KINDS$instance = new ProblemCode('RUN_MIXES_KINDS', 26);
      ProblemCode$RUNG_CARRIES_TARGETS$instance = new ProblemCode('RUNG_CARRIES_TARGETS', 27);
      ProblemCode$DROP_VALUE_ON_NOT_DROP$instance = new ProblemCode('DROP_VALUE_ON_NOT_DROP', 28);
      ProblemCode$DROP_VALUE_ON_LATER_RUNG$instance = new ProblemCode('DROP_VALUE_ON_LATER_RUNG', 29);
      ProblemCode$DROP_WITHOUT_LOAD$instance = new ProblemCode('DROP_WITHOUT_LOAD', 30);
    } catch ($p) {
      var reason = $p;
      ProblemCode$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  var ProblemCode$MALFORMED$instance;
  var ProblemCode$MISSING_VERSION$instance;
  var ProblemCode$NEWER_VERSION$instance;
  var ProblemCode$OLDER_VERSION$instance;
  var ProblemCode$NO_EDIT_MARKER$instance;
  var ProblemCode$STALE_BASE$instance;
  var ProblemCode$PROGRAM_MISMATCH$instance;
  var ProblemCode$PROGRAM_MISSING$instance;
  var ProblemCode$DUPLICATE_ID$instance;
  var ProblemCode$DANGLING_SLOT_TEMPLATE$instance;
  var ProblemCode$INVALID_PHASE$instance;
  var ProblemCode$DANGLING_TEMPLATE_EXERCISE$instance;
  var ProblemCode$DANGLING_SET$instance;
  var ProblemCode$DANGLING_EXERCISE$instance;
  var ProblemCode$EMPTY_NAME$instance;
  var ProblemCode$INVALID_POSITION$instance;
  var ProblemCode$INVALID_SET_INDEX$instance;
  var ProblemCode$INVALID_REPS$instance;
  var ProblemCode$INVALID_HOLD$instance;
  var ProblemCode$COUNTED_AND_HELD$instance;
  var ProblemCode$INVALID_LOAD$instance;
  var ProblemCode$INVALID_RPE$instance;
  var ProblemCode$INVALID_REST$instance;
  var ProblemCode$RUNG_WITHOUT_ANCHOR$instance;
  var ProblemCode$RUNG_UNDER_WARMUP$instance;
  var ProblemCode$RUNG_WITHOUT_VALUE$instance;
  var ProblemCode$RUN_MIXES_KINDS$instance;
  var ProblemCode$RUNG_CARRIES_TARGETS$instance;
  var ProblemCode$DROP_VALUE_ON_NOT_DROP$instance;
  var ProblemCode$DROP_VALUE_ON_LATER_RUNG$instance;
  var ProblemCode$DROP_WITHOUT_LOAD$instance;
  function ProblemCode$MALFORMED$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$MALFORMED$instance;
  }
  function ProblemCode$MISSING_VERSION$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$MISSING_VERSION$instance;
  }
  function ProblemCode$NEWER_VERSION$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$NEWER_VERSION$instance;
  }
  function ProblemCode$OLDER_VERSION$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$OLDER_VERSION$instance;
  }
  function ProblemCode$NO_EDIT_MARKER$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$NO_EDIT_MARKER$instance;
  }
  function ProblemCode$STALE_BASE$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$STALE_BASE$instance;
  }
  function ProblemCode$PROGRAM_MISMATCH$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$PROGRAM_MISMATCH$instance;
  }
  function ProblemCode$PROGRAM_MISSING$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$PROGRAM_MISSING$instance;
  }
  function ProblemCode$DUPLICATE_ID$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$DUPLICATE_ID$instance;
  }
  function ProblemCode$DANGLING_SLOT_TEMPLATE$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$DANGLING_SLOT_TEMPLATE$instance;
  }
  function ProblemCode$INVALID_PHASE$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$INVALID_PHASE$instance;
  }
  function ProblemCode$DANGLING_TEMPLATE_EXERCISE$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$DANGLING_TEMPLATE_EXERCISE$instance;
  }
  function ProblemCode$DANGLING_SET$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$DANGLING_SET$instance;
  }
  function ProblemCode$DANGLING_EXERCISE$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$DANGLING_EXERCISE$instance;
  }
  function ProblemCode$EMPTY_NAME$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$EMPTY_NAME$instance;
  }
  function ProblemCode$INVALID_POSITION$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$INVALID_POSITION$instance;
  }
  function ProblemCode$INVALID_SET_INDEX$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$INVALID_SET_INDEX$instance;
  }
  function ProblemCode$INVALID_REPS$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$INVALID_REPS$instance;
  }
  function ProblemCode$INVALID_HOLD$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$INVALID_HOLD$instance;
  }
  function ProblemCode$COUNTED_AND_HELD$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$COUNTED_AND_HELD$instance;
  }
  function ProblemCode$INVALID_LOAD$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$INVALID_LOAD$instance;
  }
  function ProblemCode$INVALID_RPE$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$INVALID_RPE$instance;
  }
  function ProblemCode$INVALID_REST$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$INVALID_REST$instance;
  }
  function ProblemCode$RUNG_WITHOUT_ANCHOR$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$RUNG_WITHOUT_ANCHOR$instance;
  }
  function ProblemCode$RUNG_UNDER_WARMUP$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$RUNG_UNDER_WARMUP$instance;
  }
  function ProblemCode$RUNG_WITHOUT_VALUE$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$RUNG_WITHOUT_VALUE$instance;
  }
  function ProblemCode$RUN_MIXES_KINDS$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$RUN_MIXES_KINDS$instance;
  }
  function ProblemCode$RUNG_CARRIES_TARGETS$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$RUNG_CARRIES_TARGETS$instance;
  }
  function ProblemCode$DROP_VALUE_ON_NOT_DROP$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$DROP_VALUE_ON_NOT_DROP$instance;
  }
  function ProblemCode$DROP_VALUE_ON_LATER_RUNG$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$DROP_VALUE_ON_LATER_RUNG$instance;
  }
  function ProblemCode$DROP_WITHOUT_LOAD$getInstance() {
    ProblemCode$static_init();
    return ProblemCode$DROP_WITHOUT_LOAD$instance;
  }
  function ProblemCode(name, ordinal) {
    Enum.call(this, name, ordinal);
  }
  function ProgramProblem(code, path, detail) {
    path = path === VOID ? '' : path;
    detail = detail === VOID ? null : detail;
    this.t1b_1 = code;
    this.u1b_1 = path;
    this.v1b_1 = detail;
  }
  protoOf(ProgramProblem).toString = function () {
    return 'ProgramProblem(' + 'code=' + this.t1b_1.toString() + ', ' + 'path=' + this.u1b_1 + ', ' + 'detail=' + this.v1b_1 + ')';
  };
  protoOf(ProgramProblem).hashCode = function () {
    var result = this.t1b_1.hashCode();
    result = imul(result, 31) + getStringHashCode(this.u1b_1) | 0;
    result = imul(result, 31) + (this.v1b_1 == null ? 0 : getStringHashCode(this.v1b_1)) | 0;
    return result;
  };
  protoOf(ProgramProblem).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof ProgramProblem))
      return false;
    if (!this.t1b_1.equals(other.t1b_1))
      return false;
    if (!(this.u1b_1 === other.u1b_1))
      return false;
    if (!(this.v1b_1 == other.v1b_1))
      return false;
    return true;
  };
  function ProgramFormatException(problem, cause) {
    cause = cause === VOID ? null : cause;
    Exception$Exception_init_$Init$(problem.t1b_1.l2_1, cause, this);
    captureStack(this, ProgramFormatException);
    this.w1b_1 = problem;
  }
  var ProgramDocumentCodec$instance;
  function ProgramDocumentCodec$getInstance() {
    if (ProgramDocumentCodec$instance == null)
      new ProgramDocumentCodec();
    return ProgramDocumentCodec$instance;
  }
  function ProgramDocumentCodec$parseOrRefuse($this, text) {
    var tmp;
    try {
      tmp = Json$Default$getInstance().sz(text);
    } catch ($p) {
      if ($p instanceof SerializationException) {
        var malformed = $p;
        throw new ProgramFormatException(new ProgramProblem(ProblemCode$MALFORMED$getInstance()), malformed);
      } else {
        throw $p;
      }
    }
    return tmp;
  }
  function ProgramDocumentCodec$versionOf($this, element) {
    var tmp0_safe_receiver = element instanceof JsonObject ? element : null;
    var tmp = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.d12('formatVersion');
    var tmp1_safe_receiver = tmp instanceof JsonPrimitive ? tmp : null;
    var tmp2_elvis_lhs = tmp1_safe_receiver == null ? null : get_intOrNull(tmp1_safe_receiver);
    var tmp_0;
    if (tmp2_elvis_lhs == null) {
      throw new ProgramFormatException(new ProgramProblem(ProblemCode$MISSING_VERSION$getInstance()));
    } else {
      tmp_0 = tmp2_elvis_lhs;
    }
    return tmp_0;
  }
  function ProgramDocumentCodec$refuseUnreadable($this, version) {
    var tmp;
    if (version > 9) {
      tmp = new ProgramProblem(ProblemCode$NEWER_VERSION$getInstance(), VOID, version.toString());
    } else if (version < 4) {
      tmp = new ProgramProblem(ProblemCode$OLDER_VERSION$getInstance(), VOID, version.toString());
    } else {
      return Unit$instance;
    }
    var problem = tmp;
    throw new ProgramFormatException(problem);
  }
  function ProgramDocumentCodec$bodyOrRefuse($this, element) {
    var tmp;
    try {
      // Inline function 'kotlinx.serialization.json.decodeFromJsonElement' call
      var this_0 = $this.z1b_1;
      // Inline function 'kotlinx.serialization.serializer' call
      var this_1 = this_0.jj();
      // Inline function 'kotlinx.serialization.internal.cast' call
      var this_2 = serializer(this_1, createKType(getKClass(ProgramDocument), arrayOf([]), false));
      var tmp$ret$1 = isInterface(this_2, KSerializer) ? this_2 : THROW_CCE();
      tmp = this_0.rz(tmp$ret$1, element);
    } catch ($p) {
      if ($p instanceof SerializationException) {
        var malformed = $p;
        throw new ProgramFormatException(new ProgramProblem(ProblemCode$MALFORMED$getInstance()), malformed);
      } else {
        throw $p;
      }
    }
    return tmp;
  }
  function ProgramDocumentCodec$ProgramDocumentCodec$json$lambda($this$Json) {
    $this$Json.n10_1 = true;
    $this$Json.l10_1 = true;
    $this$Json.j10_1 = true;
    return Unit$instance;
  }
  function ProgramDocumentCodec() {
    ProgramDocumentCodec$instance = this;
    this.x1b_1 = 9;
    this.y1b_1 = 4;
    this.z1b_1 = Json(VOID, ProgramDocumentCodec$ProgramDocumentCodec$json$lambda);
  }
  protoOf(ProgramDocumentCodec).a1c = function (text) {
    var element = ProgramDocumentCodec$parseOrRefuse(this, text);
    ProgramDocumentCodec$refuseUnreadable(this, ProgramDocumentCodec$versionOf(this, element));
    return ProgramDocumentCodec$bodyOrRefuse(this, element);
  };
  function get_json() {
    _init_properties_ProgramJson_kt__8o3jdm();
    return json;
  }
  var json;
  function programFormatVersion() {
    _init_properties_ProgramJson_kt__8o3jdm();
    return 9;
  }
  function programMinimumFormatVersion() {
    _init_properties_ProgramJson_kt__8o3jdm();
    return 4;
  }
  function validateJson(documentJson) {
    _init_properties_ProgramJson_kt__8o3jdm();
    var tmp;
    try {
      // Inline function 'kotlin.collections.map' call
      var this_0 = validate(ProgramDocumentCodec$getInstance().a1c(documentJson));
      // Inline function 'kotlin.collections.mapTo' call
      var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_0, 10));
      var _iterator__ex2g4s = this_0.t();
      while (_iterator__ex2g4s.u()) {
        var item = _iterator__ex2g4s.v();
        var tmp$ret$2 = toOut(item);
        destination.y(tmp$ret$2);
      }
      tmp = destination;
    } catch ($p) {
      var tmp_0;
      if ($p instanceof ProgramFormatException) {
        var refused = $p;
        tmp_0 = listOf(toOut(refused.w1b_1));
      } else {
        throw $p;
      }
      tmp = tmp_0;
    }
    var problems = tmp;
    var tmp0 = get_json();
    // Inline function 'kotlinx.serialization.json.Json.encodeToString' call
    var value = new ValidateOut(problems);
    // Inline function 'kotlinx.serialization.serializer' call
    var this_1 = tmp0.jj();
    // Inline function 'kotlinx.serialization.internal.cast' call
    var this_2 = serializer(this_1, createKType(getKClass(ValidateOut), arrayOf([]), false));
    var tmp$ret$4 = isInterface(this_2, KSerializer) ? this_2 : THROW_CCE();
    return tmp0.pz(tmp$ret$4, value);
  }
  function planJson(snapshotJson, editJson) {
    _init_properties_ProgramJson_kt__8o3jdm();
    var tmp;
    try {
      tmp = plan(ProgramDocumentCodec$getInstance().a1c(snapshotJson), ProgramDocumentCodec$getInstance().a1c(editJson));
    } catch ($p) {
      if ($p instanceof ProgramFormatException) {
        var refused = $p;
        var tmp0 = get_json();
        // Inline function 'kotlinx.serialization.json.Json.encodeToString' call
        var value = new PlanOut(false, VOID, VOID, listOf(toOut(refused.w1b_1)));
        // Inline function 'kotlinx.serialization.serializer' call
        var this_0 = tmp0.jj();
        // Inline function 'kotlinx.serialization.internal.cast' call
        var this_1 = serializer(this_0, createKType(getKClass(PlanOut), arrayOf([]), false));
        var tmp$ret$1 = isInterface(this_1, KSerializer) ? this_1 : THROW_CCE();
        return tmp0.pz(tmp$ret$1, value);
      } else {
        throw $p;
      }
    }
    var result = tmp;
    var tmp_0;
    if (result instanceof PlanResult$Refused) {
      var tmp0_0 = get_json();
      // Inline function 'kotlin.collections.map' call
      var this_2 = result.k1c_1;
      // Inline function 'kotlin.collections.mapTo' call
      var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_2, 10));
      var _iterator__ex2g4s = this_2.t();
      while (_iterator__ex2g4s.u()) {
        var item = _iterator__ex2g4s.v();
        var tmp$ret$5 = toOut(item);
        destination.y(tmp$ret$5);
      }
      // Inline function 'kotlinx.serialization.json.Json.encodeToString' call
      var value_0 = new PlanOut(false, VOID, VOID, destination);
      // Inline function 'kotlinx.serialization.serializer' call
      var this_3 = tmp0_0.jj();
      // Inline function 'kotlinx.serialization.internal.cast' call
      var this_4 = serializer(this_3, createKType(getKClass(PlanOut), arrayOf([]), false));
      var tmp$ret$7 = isInterface(this_4, KSerializer) ? this_4 : THROW_CCE();
      tmp_0 = tmp0_0.pz(tmp$ret$7, value_0);
    } else {
      if (result instanceof PlanResult$Ready) {
        var tmp0_1 = get_json();
        // Inline function 'kotlin.collections.map' call
        var this_5 = result.b1c_1;
        // Inline function 'kotlin.collections.mapTo' call
        var destination_0 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_5, 10));
        var _iterator__ex2g4s_0 = this_5.t();
        while (_iterator__ex2g4s_0.u()) {
          var item_0 = _iterator__ex2g4s_0.v();
          var tmp$ret$11 = new ChangeOut(item_0.d1c_1.l2_1, item_0.e1c_1, item_0.f1c_1, item_0.g1c_1);
          destination_0.y(tmp$ret$11);
        }
        // Inline function 'kotlin.collections.map' call
        var this_6 = result.c1c_1;
        // Inline function 'kotlin.collections.mapTo' call
        var destination_1 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_6, 10));
        var _iterator__ex2g4s_1 = this_6.t();
        while (_iterator__ex2g4s_1.u()) {
          var item_1 = _iterator__ex2g4s_1.v();
          var tmp$ret$14 = new WarningOut(item_1.h1c_1.l2_1, item_1.i1c_1, item_1.j1c_1);
          destination_1.y(tmp$ret$14);
        }
        // Inline function 'kotlinx.serialization.json.Json.encodeToString' call
        var value_1 = new PlanOut(true, destination_0, destination_1);
        // Inline function 'kotlinx.serialization.serializer' call
        var this_7 = tmp0_1.jj();
        // Inline function 'kotlinx.serialization.internal.cast' call
        var this_8 = serializer(this_7, createKType(getKClass(PlanOut), arrayOf([]), false));
        var tmp$ret$16 = isInterface(this_8, KSerializer) ? this_8 : THROW_CCE();
        tmp_0 = tmp0_1.pz(tmp$ret$16, value_1);
      } else {
        throwNoWhenBranchMatchedException(result);
      }
    }
    return tmp_0;
  }
  var ProblemOut$Companion$instance;
  var ProblemOut$$serializer$instance;
  function ProblemOut$$serializer$getInstance() {
    if (ProblemOut$$serializer$instance == null)
      new ProblemOut$$serializer();
    return ProblemOut$$serializer$instance;
  }
  function ProblemOut$Companion() {
  }
  function ProblemOut$$serializer() {
    ProblemOut$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.ProblemOut', this, 3);
    tmp0_serialDesc.dq('code', false);
    tmp0_serialDesc.dq('path', false);
    tmp0_serialDesc.dq('detail', true);
    this.l1c_1 = tmp0_serialDesc;
  }
  protoOf(ProblemOut$$serializer).m1c = function (encoder, value) {
    var tmp0_desc = this.l1c_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    tmp1_output.jk(tmp0_desc, 0, value.n1c_1);
    tmp1_output.jk(tmp0_desc, 1, value.o1c_1);
    if (tmp1_output.rk(tmp0_desc, 2) ? true : !(value.p1c_1 == null)) {
      tmp1_output.nk(tmp0_desc, 2, StringSerializer$getInstance(), value.p1c_1);
    }
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(ProblemOut$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.m1c(encoder, tmp instanceof ProblemOut ? tmp : THROW_CCE());
  };
  protoOf(ProblemOut$$serializer).uf = function (decoder) {
    var tmp0_desc = this.l1c_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = null;
    var tmp5_local1 = null;
    var tmp6_local2 = null;
    var tmp7_input = decoder.ui(tmp0_desc);
    if (tmp7_input.kj()) {
      tmp4_local0 = tmp7_input.ej(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
      tmp5_local1 = tmp7_input.ej(tmp0_desc, 1);
      tmp3_bitMask0 = tmp3_bitMask0 | 2;
      tmp6_local2 = tmp7_input.ij(tmp0_desc, 2, StringSerializer$getInstance(), tmp6_local2);
      tmp3_bitMask0 = tmp3_bitMask0 | 4;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp7_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp7_input.ej(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          case 1:
            tmp5_local1 = tmp7_input.ej(tmp0_desc, 1);
            tmp3_bitMask0 = tmp3_bitMask0 | 2;
            break;
          case 2:
            tmp6_local2 = tmp7_input.ij(tmp0_desc, 2, StringSerializer$getInstance(), tmp6_local2);
            tmp3_bitMask0 = tmp3_bitMask0 | 4;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp7_input.vi(tmp0_desc);
    return ProblemOut$ProblemOut_init_$Create$(tmp3_bitMask0, tmp4_local0, tmp5_local1, tmp6_local2, null);
  };
  protoOf(ProblemOut$$serializer).sf = function () {
    return this.l1c_1;
  };
  protoOf(ProblemOut$$serializer).sq = function () {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [StringSerializer$getInstance(), StringSerializer$getInstance(), get_nullable(StringSerializer$getInstance())];
  };
  function ProblemOut$ProblemOut_init_$Init$(seen0, code, path, detail, serializationConstructorMarker, $this) {
    if (!(3 === (3 & seen0))) {
      throwMissingFieldException(seen0, 3, ProblemOut$$serializer$getInstance().l1c_1);
    }
    $this.n1c_1 = code;
    $this.o1c_1 = path;
    if (0 === (seen0 & 4))
      $this.p1c_1 = null;
    else
      $this.p1c_1 = detail;
    return $this;
  }
  function ProblemOut$ProblemOut_init_$Create$(seen0, code, path, detail, serializationConstructorMarker) {
    return ProblemOut$ProblemOut_init_$Init$(seen0, code, path, detail, serializationConstructorMarker, objectCreate(protoOf(ProblemOut)));
  }
  function ProblemOut(code, path, detail) {
    detail = detail === VOID ? null : detail;
    this.n1c_1 = code;
    this.o1c_1 = path;
    this.p1c_1 = detail;
  }
  protoOf(ProblemOut).toString = function () {
    return 'ProblemOut(' + 'code=' + this.n1c_1 + ', ' + 'path=' + this.o1c_1 + ', ' + 'detail=' + this.p1c_1 + ')';
  };
  protoOf(ProblemOut).hashCode = function () {
    var result = getStringHashCode(this.n1c_1);
    result = imul(result, 31) + getStringHashCode(this.o1c_1) | 0;
    result = imul(result, 31) + (this.p1c_1 == null ? 0 : getStringHashCode(this.p1c_1)) | 0;
    return result;
  };
  protoOf(ProblemOut).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof ProblemOut))
      return false;
    if (!(this.n1c_1 === other.n1c_1))
      return false;
    if (!(this.o1c_1 === other.o1c_1))
      return false;
    if (!(this.p1c_1 == other.p1c_1))
      return false;
    return true;
  };
  var ChangeOut$Companion$instance;
  var ChangeOut$$serializer$instance;
  function ChangeOut$$serializer$getInstance() {
    if (ChangeOut$$serializer$instance == null)
      new ChangeOut$$serializer();
    return ChangeOut$$serializer$instance;
  }
  function ChangeOut$Companion() {
  }
  function ChangeOut$$serializer() {
    ChangeOut$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.ChangeOut', this, 4);
    tmp0_serialDesc.dq('kind', false);
    tmp0_serialDesc.dq('id', false);
    tmp0_serialDesc.dq('name', true);
    tmp0_serialDesc.dq('detail', true);
    this.q1c_1 = tmp0_serialDesc;
  }
  protoOf(ChangeOut$$serializer).r1c = function (encoder, value) {
    var tmp0_desc = this.q1c_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    tmp1_output.jk(tmp0_desc, 0, value.s1c_1);
    tmp1_output.jk(tmp0_desc, 1, value.t1c_1);
    if (tmp1_output.rk(tmp0_desc, 2) ? true : !(value.u1c_1 == null)) {
      tmp1_output.nk(tmp0_desc, 2, StringSerializer$getInstance(), value.u1c_1);
    }
    if (tmp1_output.rk(tmp0_desc, 3) ? true : !(value.v1c_1 == null)) {
      tmp1_output.nk(tmp0_desc, 3, StringSerializer$getInstance(), value.v1c_1);
    }
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(ChangeOut$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.r1c(encoder, tmp instanceof ChangeOut ? tmp : THROW_CCE());
  };
  protoOf(ChangeOut$$serializer).uf = function (decoder) {
    var tmp0_desc = this.q1c_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = null;
    var tmp5_local1 = null;
    var tmp6_local2 = null;
    var tmp7_local3 = null;
    var tmp8_input = decoder.ui(tmp0_desc);
    if (tmp8_input.kj()) {
      tmp4_local0 = tmp8_input.ej(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
      tmp5_local1 = tmp8_input.ej(tmp0_desc, 1);
      tmp3_bitMask0 = tmp3_bitMask0 | 2;
      tmp6_local2 = tmp8_input.ij(tmp0_desc, 2, StringSerializer$getInstance(), tmp6_local2);
      tmp3_bitMask0 = tmp3_bitMask0 | 4;
      tmp7_local3 = tmp8_input.ij(tmp0_desc, 3, StringSerializer$getInstance(), tmp7_local3);
      tmp3_bitMask0 = tmp3_bitMask0 | 8;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp8_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp8_input.ej(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          case 1:
            tmp5_local1 = tmp8_input.ej(tmp0_desc, 1);
            tmp3_bitMask0 = tmp3_bitMask0 | 2;
            break;
          case 2:
            tmp6_local2 = tmp8_input.ij(tmp0_desc, 2, StringSerializer$getInstance(), tmp6_local2);
            tmp3_bitMask0 = tmp3_bitMask0 | 4;
            break;
          case 3:
            tmp7_local3 = tmp8_input.ij(tmp0_desc, 3, StringSerializer$getInstance(), tmp7_local3);
            tmp3_bitMask0 = tmp3_bitMask0 | 8;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp8_input.vi(tmp0_desc);
    return ChangeOut$ChangeOut_init_$Create$(tmp3_bitMask0, tmp4_local0, tmp5_local1, tmp6_local2, tmp7_local3, null);
  };
  protoOf(ChangeOut$$serializer).sf = function () {
    return this.q1c_1;
  };
  protoOf(ChangeOut$$serializer).sq = function () {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [StringSerializer$getInstance(), StringSerializer$getInstance(), get_nullable(StringSerializer$getInstance()), get_nullable(StringSerializer$getInstance())];
  };
  function ChangeOut$ChangeOut_init_$Init$(seen0, kind, id, name, detail, serializationConstructorMarker, $this) {
    if (!(3 === (3 & seen0))) {
      throwMissingFieldException(seen0, 3, ChangeOut$$serializer$getInstance().q1c_1);
    }
    $this.s1c_1 = kind;
    $this.t1c_1 = id;
    if (0 === (seen0 & 4))
      $this.u1c_1 = null;
    else
      $this.u1c_1 = name;
    if (0 === (seen0 & 8))
      $this.v1c_1 = null;
    else
      $this.v1c_1 = detail;
    return $this;
  }
  function ChangeOut$ChangeOut_init_$Create$(seen0, kind, id, name, detail, serializationConstructorMarker) {
    return ChangeOut$ChangeOut_init_$Init$(seen0, kind, id, name, detail, serializationConstructorMarker, objectCreate(protoOf(ChangeOut)));
  }
  function ChangeOut(kind, id, name, detail) {
    name = name === VOID ? null : name;
    detail = detail === VOID ? null : detail;
    this.s1c_1 = kind;
    this.t1c_1 = id;
    this.u1c_1 = name;
    this.v1c_1 = detail;
  }
  protoOf(ChangeOut).toString = function () {
    return 'ChangeOut(' + 'kind=' + this.s1c_1 + ', ' + 'id=' + this.t1c_1 + ', ' + 'name=' + this.u1c_1 + ', ' + 'detail=' + this.v1c_1 + ')';
  };
  protoOf(ChangeOut).hashCode = function () {
    var result = getStringHashCode(this.s1c_1);
    result = imul(result, 31) + getStringHashCode(this.t1c_1) | 0;
    result = imul(result, 31) + (this.u1c_1 == null ? 0 : getStringHashCode(this.u1c_1)) | 0;
    result = imul(result, 31) + (this.v1c_1 == null ? 0 : getStringHashCode(this.v1c_1)) | 0;
    return result;
  };
  protoOf(ChangeOut).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof ChangeOut))
      return false;
    if (!(this.s1c_1 === other.s1c_1))
      return false;
    if (!(this.t1c_1 === other.t1c_1))
      return false;
    if (!(this.u1c_1 == other.u1c_1))
      return false;
    if (!(this.v1c_1 == other.v1c_1))
      return false;
    return true;
  };
  var WarningOut$Companion$instance;
  var WarningOut$$serializer$instance;
  function WarningOut$$serializer$getInstance() {
    if (WarningOut$$serializer$instance == null)
      new WarningOut$$serializer();
    return WarningOut$$serializer$instance;
  }
  function WarningOut$Companion() {
  }
  function WarningOut$$serializer() {
    WarningOut$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.WarningOut', this, 3);
    tmp0_serialDesc.dq('code', false);
    tmp0_serialDesc.dq('id', true);
    tmp0_serialDesc.dq('name', true);
    this.w1c_1 = tmp0_serialDesc;
  }
  protoOf(WarningOut$$serializer).x1c = function (encoder, value) {
    var tmp0_desc = this.w1c_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    tmp1_output.jk(tmp0_desc, 0, value.y1c_1);
    if (tmp1_output.rk(tmp0_desc, 1) ? true : !(value.z1c_1 == null)) {
      tmp1_output.nk(tmp0_desc, 1, StringSerializer$getInstance(), value.z1c_1);
    }
    if (tmp1_output.rk(tmp0_desc, 2) ? true : !(value.a1d_1 == null)) {
      tmp1_output.nk(tmp0_desc, 2, StringSerializer$getInstance(), value.a1d_1);
    }
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(WarningOut$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.x1c(encoder, tmp instanceof WarningOut ? tmp : THROW_CCE());
  };
  protoOf(WarningOut$$serializer).uf = function (decoder) {
    var tmp0_desc = this.w1c_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = null;
    var tmp5_local1 = null;
    var tmp6_local2 = null;
    var tmp7_input = decoder.ui(tmp0_desc);
    if (tmp7_input.kj()) {
      tmp4_local0 = tmp7_input.ej(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
      tmp5_local1 = tmp7_input.ij(tmp0_desc, 1, StringSerializer$getInstance(), tmp5_local1);
      tmp3_bitMask0 = tmp3_bitMask0 | 2;
      tmp6_local2 = tmp7_input.ij(tmp0_desc, 2, StringSerializer$getInstance(), tmp6_local2);
      tmp3_bitMask0 = tmp3_bitMask0 | 4;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp7_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp7_input.ej(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          case 1:
            tmp5_local1 = tmp7_input.ij(tmp0_desc, 1, StringSerializer$getInstance(), tmp5_local1);
            tmp3_bitMask0 = tmp3_bitMask0 | 2;
            break;
          case 2:
            tmp6_local2 = tmp7_input.ij(tmp0_desc, 2, StringSerializer$getInstance(), tmp6_local2);
            tmp3_bitMask0 = tmp3_bitMask0 | 4;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp7_input.vi(tmp0_desc);
    return WarningOut$WarningOut_init_$Create$(tmp3_bitMask0, tmp4_local0, tmp5_local1, tmp6_local2, null);
  };
  protoOf(WarningOut$$serializer).sf = function () {
    return this.w1c_1;
  };
  protoOf(WarningOut$$serializer).sq = function () {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [StringSerializer$getInstance(), get_nullable(StringSerializer$getInstance()), get_nullable(StringSerializer$getInstance())];
  };
  function WarningOut$WarningOut_init_$Init$(seen0, code, id, name, serializationConstructorMarker, $this) {
    if (!(1 === (1 & seen0))) {
      throwMissingFieldException(seen0, 1, WarningOut$$serializer$getInstance().w1c_1);
    }
    $this.y1c_1 = code;
    if (0 === (seen0 & 2))
      $this.z1c_1 = null;
    else
      $this.z1c_1 = id;
    if (0 === (seen0 & 4))
      $this.a1d_1 = null;
    else
      $this.a1d_1 = name;
    return $this;
  }
  function WarningOut$WarningOut_init_$Create$(seen0, code, id, name, serializationConstructorMarker) {
    return WarningOut$WarningOut_init_$Init$(seen0, code, id, name, serializationConstructorMarker, objectCreate(protoOf(WarningOut)));
  }
  function WarningOut(code, id, name) {
    id = id === VOID ? null : id;
    name = name === VOID ? null : name;
    this.y1c_1 = code;
    this.z1c_1 = id;
    this.a1d_1 = name;
  }
  protoOf(WarningOut).toString = function () {
    return 'WarningOut(' + 'code=' + this.y1c_1 + ', ' + 'id=' + this.z1c_1 + ', ' + 'name=' + this.a1d_1 + ')';
  };
  protoOf(WarningOut).hashCode = function () {
    var result = getStringHashCode(this.y1c_1);
    result = imul(result, 31) + (this.z1c_1 == null ? 0 : getStringHashCode(this.z1c_1)) | 0;
    result = imul(result, 31) + (this.a1d_1 == null ? 0 : getStringHashCode(this.a1d_1)) | 0;
    return result;
  };
  protoOf(WarningOut).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof WarningOut))
      return false;
    if (!(this.y1c_1 === other.y1c_1))
      return false;
    if (!(this.z1c_1 == other.z1c_1))
      return false;
    if (!(this.a1d_1 == other.a1d_1))
      return false;
    return true;
  };
  var ValidateOut$Companion$instance;
  function ValidateOut$Companion$getInstance() {
    ValidateOut$static_init();
    return ValidateOut$Companion$instance;
  }
  function ValidateOut$Companion$ValidateOut$Companion$$childSerializers$_anonymous__8fdhai() {
    return new ArrayListSerializer(ProblemOut$$serializer$getInstance());
  }
  var ValidateOut$$serializer$instance;
  function ValidateOut$$serializer$getInstance() {
    if (ValidateOut$$serializer$instance == null)
      new ValidateOut$$serializer();
    return ValidateOut$$serializer$instance;
  }
  var ValidateOut$static_init_state;
  function ValidateOut$static_init() {
    var state = ValidateOut$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ValidateOut);
    }
    ValidateOut$static_init_state = 0;
    try {
      if (ValidateOut$Companion$instance == null)
        new ValidateOut$Companion();
    } catch ($p) {
      var reason = $p;
      ValidateOut$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function ValidateOut$Companion() {
    ValidateOut$Companion$instance = this;
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    this.b1d_1 = [lazy(tmp, ValidateOut$Companion$ValidateOut$Companion$$childSerializers$_anonymous__8fdhai)];
  }
  function ValidateOut$$serializer() {
    ValidateOut$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.ValidateOut', this, 1);
    tmp0_serialDesc.dq('problems', false);
    this.c1d_1 = tmp0_serialDesc;
  }
  protoOf(ValidateOut$$serializer).d1d = function (encoder, value) {
    var tmp0_desc = this.c1d_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    var tmp2_cached = ValidateOut$Companion$getInstance().b1d_1;
    tmp1_output.lk(tmp0_desc, 0, tmp2_cached[0].a2(), value.e1d_1);
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(ValidateOut$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.d1d(encoder, tmp instanceof ValidateOut ? tmp : THROW_CCE());
  };
  protoOf(ValidateOut$$serializer).uf = function (decoder) {
    var tmp0_desc = this.c1d_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = null;
    var tmp5_input = decoder.ui(tmp0_desc);
    var tmp6_cached = ValidateOut$Companion$getInstance().b1d_1;
    if (tmp5_input.kj()) {
      tmp4_local0 = tmp5_input.gj(tmp0_desc, 0, tmp6_cached[0].a2(), tmp4_local0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp5_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp5_input.gj(tmp0_desc, 0, tmp6_cached[0].a2(), tmp4_local0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp5_input.vi(tmp0_desc);
    return ValidateOut$ValidateOut_init_$Create$(tmp3_bitMask0, tmp4_local0, null);
  };
  protoOf(ValidateOut$$serializer).sf = function () {
    return this.c1d_1;
  };
  protoOf(ValidateOut$$serializer).sq = function () {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [ValidateOut$Companion$getInstance().b1d_1[0].a2()];
  };
  function ValidateOut$ValidateOut_init_$Init$(seen0, problems, serializationConstructorMarker, $this) {
    ValidateOut$static_init();
    if (!(1 === (1 & seen0))) {
      throwMissingFieldException(seen0, 1, ValidateOut$$serializer$getInstance().c1d_1);
    }
    $this.e1d_1 = problems;
    return $this;
  }
  function ValidateOut$ValidateOut_init_$Create$(seen0, problems, serializationConstructorMarker) {
    return ValidateOut$ValidateOut_init_$Init$(seen0, problems, serializationConstructorMarker, objectCreate(protoOf(ValidateOut)));
  }
  function ValidateOut(problems) {
    ValidateOut$Companion$getInstance();
    ValidateOut$static_init();
    this.e1d_1 = problems;
  }
  protoOf(ValidateOut).toString = function () {
    return 'ValidateOut(' + 'problems=' + toString(this.e1d_1) + ')';
  };
  protoOf(ValidateOut).hashCode = function () {
    return hashCode(this.e1d_1);
  };
  protoOf(ValidateOut).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof ValidateOut))
      return false;
    if (!equals(this.e1d_1, other.e1d_1))
      return false;
    return true;
  };
  var PlanOut$Companion$instance;
  function PlanOut$Companion$getInstance() {
    PlanOut$static_init();
    return PlanOut$Companion$instance;
  }
  function PlanOut$Companion$PlanOut$Companion$$childSerializers$_anonymous__6ixjtw() {
    return new ArrayListSerializer(ChangeOut$$serializer$getInstance());
  }
  function PlanOut$Companion$PlanOut$Companion$$childSerializers$_anonymous__6ixjtw_0() {
    return new ArrayListSerializer(WarningOut$$serializer$getInstance());
  }
  function PlanOut$Companion$PlanOut$Companion$$childSerializers$_anonymous__6ixjtw_1() {
    return new ArrayListSerializer(ProblemOut$$serializer$getInstance());
  }
  var PlanOut$$serializer$instance;
  function PlanOut$$serializer$getInstance() {
    if (PlanOut$$serializer$instance == null)
      new PlanOut$$serializer();
    return PlanOut$$serializer$instance;
  }
  var PlanOut$static_init_state;
  function PlanOut$static_init() {
    var state = PlanOut$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(PlanOut);
    }
    PlanOut$static_init_state = 0;
    try {
      if (PlanOut$Companion$instance == null)
        new PlanOut$Companion();
    } catch ($p) {
      var reason = $p;
      PlanOut$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function PlanOut$Companion() {
    PlanOut$Companion$instance = this;
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    var tmp_0 = lazy(tmp, PlanOut$Companion$PlanOut$Companion$$childSerializers$_anonymous__6ixjtw);
    var tmp_1 = LazyThreadSafetyMode$PUBLICATION$getInstance();
    var tmp_2 = lazy(tmp_1, PlanOut$Companion$PlanOut$Companion$$childSerializers$_anonymous__6ixjtw_0);
    var tmp_3 = LazyThreadSafetyMode$PUBLICATION$getInstance();
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    this.f1d_1 = [null, tmp_0, tmp_2, lazy(tmp_3, PlanOut$Companion$PlanOut$Companion$$childSerializers$_anonymous__6ixjtw_1)];
  }
  function PlanOut$$serializer() {
    PlanOut$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.PlanOut', this, 4);
    tmp0_serialDesc.dq('ok', false);
    tmp0_serialDesc.dq('changes', true);
    tmp0_serialDesc.dq('warnings', true);
    tmp0_serialDesc.dq('problems', true);
    this.g1d_1 = tmp0_serialDesc;
  }
  protoOf(PlanOut$$serializer).h1d = function (encoder, value) {
    var tmp0_desc = this.g1d_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    var tmp2_cached = PlanOut$Companion$getInstance().f1d_1;
    tmp1_output.bk(tmp0_desc, 0, value.i1d_1);
    if (tmp1_output.rk(tmp0_desc, 1) ? true : !equals(value.j1d_1, emptyList())) {
      tmp1_output.lk(tmp0_desc, 1, tmp2_cached[1].a2(), value.j1d_1);
    }
    if (tmp1_output.rk(tmp0_desc, 2) ? true : !equals(value.k1d_1, emptyList())) {
      tmp1_output.lk(tmp0_desc, 2, tmp2_cached[2].a2(), value.k1d_1);
    }
    if (tmp1_output.rk(tmp0_desc, 3) ? true : !equals(value.l1d_1, emptyList())) {
      tmp1_output.lk(tmp0_desc, 3, tmp2_cached[3].a2(), value.l1d_1);
    }
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(PlanOut$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.h1d(encoder, tmp instanceof PlanOut ? tmp : THROW_CCE());
  };
  protoOf(PlanOut$$serializer).uf = function (decoder) {
    var tmp0_desc = this.g1d_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = false;
    var tmp5_local1 = null;
    var tmp6_local2 = null;
    var tmp7_local3 = null;
    var tmp8_input = decoder.ui(tmp0_desc);
    var tmp9_cached = PlanOut$Companion$getInstance().f1d_1;
    if (tmp8_input.kj()) {
      tmp4_local0 = tmp8_input.wi(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
      tmp5_local1 = tmp8_input.gj(tmp0_desc, 1, tmp9_cached[1].a2(), tmp5_local1);
      tmp3_bitMask0 = tmp3_bitMask0 | 2;
      tmp6_local2 = tmp8_input.gj(tmp0_desc, 2, tmp9_cached[2].a2(), tmp6_local2);
      tmp3_bitMask0 = tmp3_bitMask0 | 4;
      tmp7_local3 = tmp8_input.gj(tmp0_desc, 3, tmp9_cached[3].a2(), tmp7_local3);
      tmp3_bitMask0 = tmp3_bitMask0 | 8;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp8_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp8_input.wi(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          case 1:
            tmp5_local1 = tmp8_input.gj(tmp0_desc, 1, tmp9_cached[1].a2(), tmp5_local1);
            tmp3_bitMask0 = tmp3_bitMask0 | 2;
            break;
          case 2:
            tmp6_local2 = tmp8_input.gj(tmp0_desc, 2, tmp9_cached[2].a2(), tmp6_local2);
            tmp3_bitMask0 = tmp3_bitMask0 | 4;
            break;
          case 3:
            tmp7_local3 = tmp8_input.gj(tmp0_desc, 3, tmp9_cached[3].a2(), tmp7_local3);
            tmp3_bitMask0 = tmp3_bitMask0 | 8;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp8_input.vi(tmp0_desc);
    return PlanOut$PlanOut_init_$Create$(tmp3_bitMask0, tmp4_local0, tmp5_local1, tmp6_local2, tmp7_local3, null);
  };
  protoOf(PlanOut$$serializer).sf = function () {
    return this.g1d_1;
  };
  protoOf(PlanOut$$serializer).sq = function () {
    var tmp0_cached = PlanOut$Companion$getInstance().f1d_1;
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [BooleanSerializer$getInstance(), tmp0_cached[1].a2(), tmp0_cached[2].a2(), tmp0_cached[3].a2()];
  };
  function PlanOut$PlanOut_init_$Init$(seen0, ok, changes, warnings, problems, serializationConstructorMarker, $this) {
    PlanOut$static_init();
    if (!(1 === (1 & seen0))) {
      throwMissingFieldException(seen0, 1, PlanOut$$serializer$getInstance().g1d_1);
    }
    $this.i1d_1 = ok;
    if (0 === (seen0 & 2))
      $this.j1d_1 = emptyList();
    else
      $this.j1d_1 = changes;
    if (0 === (seen0 & 4))
      $this.k1d_1 = emptyList();
    else
      $this.k1d_1 = warnings;
    if (0 === (seen0 & 8))
      $this.l1d_1 = emptyList();
    else
      $this.l1d_1 = problems;
    return $this;
  }
  function PlanOut$PlanOut_init_$Create$(seen0, ok, changes, warnings, problems, serializationConstructorMarker) {
    return PlanOut$PlanOut_init_$Init$(seen0, ok, changes, warnings, problems, serializationConstructorMarker, objectCreate(protoOf(PlanOut)));
  }
  function PlanOut(ok, changes, warnings, problems) {
    PlanOut$Companion$getInstance();
    changes = changes === VOID ? emptyList() : changes;
    warnings = warnings === VOID ? emptyList() : warnings;
    problems = problems === VOID ? emptyList() : problems;
    PlanOut$static_init();
    this.i1d_1 = ok;
    this.j1d_1 = changes;
    this.k1d_1 = warnings;
    this.l1d_1 = problems;
  }
  protoOf(PlanOut).toString = function () {
    return 'PlanOut(' + 'ok=' + this.i1d_1 + ', ' + 'changes=' + toString(this.j1d_1) + ', ' + 'warnings=' + toString(this.k1d_1) + ', ' + 'problems=' + toString(this.l1d_1) + ')';
  };
  protoOf(PlanOut).hashCode = function () {
    var result = getBooleanHashCode(this.i1d_1);
    result = imul(result, 31) + hashCode(this.j1d_1) | 0;
    result = imul(result, 31) + hashCode(this.k1d_1) | 0;
    result = imul(result, 31) + hashCode(this.l1d_1) | 0;
    return result;
  };
  protoOf(PlanOut).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof PlanOut))
      return false;
    if (!(this.i1d_1 === other.i1d_1))
      return false;
    if (!equals(this.j1d_1, other.j1d_1))
      return false;
    if (!equals(this.k1d_1, other.k1d_1))
      return false;
    if (!equals(this.l1d_1, other.l1d_1))
      return false;
    return true;
  };
  function toOut(_this__u8e3s4) {
    _init_properties_ProgramJson_kt__8o3jdm();
    return new ProblemOut(_this__u8e3s4.t1b_1.l2_1, _this__u8e3s4.u1b_1, _this__u8e3s4.v1b_1);
  }
  function json$lambda($this$Json) {
    _init_properties_ProgramJson_kt__8o3jdm();
    $this$Json.j10_1 = true;
    $this$Json.l10_1 = true;
    return Unit$instance;
  }
  var properties_initialized_ProgramJson_kt_82zw1w;
  function _init_properties_ProgramJson_kt__8o3jdm() {
    var state = properties_initialized_ProgramJson_kt_82zw1w;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_ProgramJson_kt_82zw1w = 0;
    try {
      json = Json(VOID, json$lambda);
    } catch ($p) {
      var reason = $p;
      properties_initialized_ProgramJson_kt_82zw1w = 2;
      staticInitializationFailure(reason);
    }
  }
  var ProgramDocument$Companion$instance;
  function ProgramDocument$Companion$getInstance() {
    ProgramDocument$static_init();
    return ProgramDocument$Companion$instance;
  }
  function ProgramDocument$Companion$ProgramDocument$Companion$$childSerializers$_anonymous__czta94() {
    return new ArrayListSerializer(ProgramSlotDto$$serializer$getInstance());
  }
  function ProgramDocument$Companion$ProgramDocument$Companion$$childSerializers$_anonymous__czta94_0() {
    return new ArrayListSerializer(TemplateDto$$serializer$getInstance());
  }
  function ProgramDocument$Companion$ProgramDocument$Companion$$childSerializers$_anonymous__czta94_1() {
    return new ArrayListSerializer(TemplateExerciseDto$$serializer$getInstance());
  }
  function ProgramDocument$Companion$ProgramDocument$Companion$$childSerializers$_anonymous__czta94_2() {
    return new ArrayListSerializer(TemplateSetDto$$serializer$getInstance());
  }
  function ProgramDocument$Companion$ProgramDocument$Companion$$childSerializers$_anonymous__czta94_3() {
    return new ArrayListSerializer(ExerciseDto$$serializer$getInstance());
  }
  var ProgramDocument$$serializer$instance;
  function ProgramDocument$$serializer$getInstance() {
    if (ProgramDocument$$serializer$instance == null)
      new ProgramDocument$$serializer();
    return ProgramDocument$$serializer$instance;
  }
  var ProgramDocument$static_init_state;
  function ProgramDocument$static_init() {
    var state = ProgramDocument$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ProgramDocument);
    }
    ProgramDocument$static_init_state = 0;
    try {
      if (ProgramDocument$Companion$instance == null)
        new ProgramDocument$Companion();
    } catch ($p) {
      var reason = $p;
      ProgramDocument$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function ProgramDocument$Companion() {
    ProgramDocument$Companion$instance = this;
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    var tmp_0 = lazy(tmp, ProgramDocument$Companion$ProgramDocument$Companion$$childSerializers$_anonymous__czta94);
    var tmp_1 = LazyThreadSafetyMode$PUBLICATION$getInstance();
    var tmp_2 = lazy(tmp_1, ProgramDocument$Companion$ProgramDocument$Companion$$childSerializers$_anonymous__czta94_0);
    var tmp_3 = LazyThreadSafetyMode$PUBLICATION$getInstance();
    var tmp_4 = lazy(tmp_3, ProgramDocument$Companion$ProgramDocument$Companion$$childSerializers$_anonymous__czta94_1);
    var tmp_5 = LazyThreadSafetyMode$PUBLICATION$getInstance();
    var tmp_6 = lazy(tmp_5, ProgramDocument$Companion$ProgramDocument$Companion$$childSerializers$_anonymous__czta94_2);
    var tmp_7 = LazyThreadSafetyMode$PUBLICATION$getInstance();
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    this.m1d_1 = [null, null, null, tmp_0, tmp_2, tmp_4, tmp_6, lazy(tmp_7, ProgramDocument$Companion$ProgramDocument$Companion$$childSerializers$_anonymous__czta94_3), null];
  }
  function ProgramDocument$$serializer() {
    ProgramDocument$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.ProgramDocument', this, 9);
    tmp0_serialDesc.dq('formatVersion', false);
    tmp0_serialDesc.dq('exportedAt', false);
    tmp0_serialDesc.dq('program', false);
    tmp0_serialDesc.dq('slots', true);
    tmp0_serialDesc.dq('templates', true);
    tmp0_serialDesc.dq('templateExercises', true);
    tmp0_serialDesc.dq('templateSets', true);
    tmp0_serialDesc.dq('exercises', true);
    tmp0_serialDesc.dq('edit', true);
    this.n1d_1 = tmp0_serialDesc;
  }
  protoOf(ProgramDocument$$serializer).o1d = function (encoder, value) {
    var tmp0_desc = this.n1d_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    var tmp2_cached = ProgramDocument$Companion$getInstance().m1d_1;
    tmp1_output.ek(tmp0_desc, 0, value.p1d_1);
    tmp1_output.fk(tmp0_desc, 1, value.q1d_1);
    tmp1_output.lk(tmp0_desc, 2, ProgramDto$$serializer$getInstance(), value.r1d_1);
    if (tmp1_output.rk(tmp0_desc, 3) ? true : !equals(value.s1d_1, emptyList())) {
      tmp1_output.lk(tmp0_desc, 3, tmp2_cached[3].a2(), value.s1d_1);
    }
    if (tmp1_output.rk(tmp0_desc, 4) ? true : !equals(value.t1d_1, emptyList())) {
      tmp1_output.lk(tmp0_desc, 4, tmp2_cached[4].a2(), value.t1d_1);
    }
    if (tmp1_output.rk(tmp0_desc, 5) ? true : !equals(value.u1d_1, emptyList())) {
      tmp1_output.lk(tmp0_desc, 5, tmp2_cached[5].a2(), value.u1d_1);
    }
    if (tmp1_output.rk(tmp0_desc, 6) ? true : !equals(value.v1d_1, emptyList())) {
      tmp1_output.lk(tmp0_desc, 6, tmp2_cached[6].a2(), value.v1d_1);
    }
    if (tmp1_output.rk(tmp0_desc, 7) ? true : !equals(value.w1d_1, emptyList())) {
      tmp1_output.lk(tmp0_desc, 7, tmp2_cached[7].a2(), value.w1d_1);
    }
    if (!(value.x1d_1 == null)) {
      tmp1_output.nk(tmp0_desc, 8, EditMarker$$serializer$getInstance(), value.x1d_1);
    }
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(ProgramDocument$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.o1d(encoder, tmp instanceof ProgramDocument ? tmp : THROW_CCE());
  };
  protoOf(ProgramDocument$$serializer).uf = function (decoder) {
    var tmp0_desc = this.n1d_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = 0;
    var tmp5_local1 = new Long(0, 0);
    var tmp6_local2 = null;
    var tmp7_local3 = null;
    var tmp8_local4 = null;
    var tmp9_local5 = null;
    var tmp10_local6 = null;
    var tmp11_local7 = null;
    var tmp12_local8 = null;
    var tmp13_input = decoder.ui(tmp0_desc);
    var tmp14_cached = ProgramDocument$Companion$getInstance().m1d_1;
    if (tmp13_input.kj()) {
      tmp4_local0 = tmp13_input.zi(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
      tmp5_local1 = tmp13_input.aj(tmp0_desc, 1);
      tmp3_bitMask0 = tmp3_bitMask0 | 2;
      tmp6_local2 = tmp13_input.gj(tmp0_desc, 2, ProgramDto$$serializer$getInstance(), tmp6_local2);
      tmp3_bitMask0 = tmp3_bitMask0 | 4;
      tmp7_local3 = tmp13_input.gj(tmp0_desc, 3, tmp14_cached[3].a2(), tmp7_local3);
      tmp3_bitMask0 = tmp3_bitMask0 | 8;
      tmp8_local4 = tmp13_input.gj(tmp0_desc, 4, tmp14_cached[4].a2(), tmp8_local4);
      tmp3_bitMask0 = tmp3_bitMask0 | 16;
      tmp9_local5 = tmp13_input.gj(tmp0_desc, 5, tmp14_cached[5].a2(), tmp9_local5);
      tmp3_bitMask0 = tmp3_bitMask0 | 32;
      tmp10_local6 = tmp13_input.gj(tmp0_desc, 6, tmp14_cached[6].a2(), tmp10_local6);
      tmp3_bitMask0 = tmp3_bitMask0 | 64;
      tmp11_local7 = tmp13_input.gj(tmp0_desc, 7, tmp14_cached[7].a2(), tmp11_local7);
      tmp3_bitMask0 = tmp3_bitMask0 | 128;
      tmp12_local8 = tmp13_input.ij(tmp0_desc, 8, EditMarker$$serializer$getInstance(), tmp12_local8);
      tmp3_bitMask0 = tmp3_bitMask0 | 256;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp13_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp13_input.zi(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          case 1:
            tmp5_local1 = tmp13_input.aj(tmp0_desc, 1);
            tmp3_bitMask0 = tmp3_bitMask0 | 2;
            break;
          case 2:
            tmp6_local2 = tmp13_input.gj(tmp0_desc, 2, ProgramDto$$serializer$getInstance(), tmp6_local2);
            tmp3_bitMask0 = tmp3_bitMask0 | 4;
            break;
          case 3:
            tmp7_local3 = tmp13_input.gj(tmp0_desc, 3, tmp14_cached[3].a2(), tmp7_local3);
            tmp3_bitMask0 = tmp3_bitMask0 | 8;
            break;
          case 4:
            tmp8_local4 = tmp13_input.gj(tmp0_desc, 4, tmp14_cached[4].a2(), tmp8_local4);
            tmp3_bitMask0 = tmp3_bitMask0 | 16;
            break;
          case 5:
            tmp9_local5 = tmp13_input.gj(tmp0_desc, 5, tmp14_cached[5].a2(), tmp9_local5);
            tmp3_bitMask0 = tmp3_bitMask0 | 32;
            break;
          case 6:
            tmp10_local6 = tmp13_input.gj(tmp0_desc, 6, tmp14_cached[6].a2(), tmp10_local6);
            tmp3_bitMask0 = tmp3_bitMask0 | 64;
            break;
          case 7:
            tmp11_local7 = tmp13_input.gj(tmp0_desc, 7, tmp14_cached[7].a2(), tmp11_local7);
            tmp3_bitMask0 = tmp3_bitMask0 | 128;
            break;
          case 8:
            tmp12_local8 = tmp13_input.ij(tmp0_desc, 8, EditMarker$$serializer$getInstance(), tmp12_local8);
            tmp3_bitMask0 = tmp3_bitMask0 | 256;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp13_input.vi(tmp0_desc);
    return ProgramDocument$ProgramDocument_init_$Create$(tmp3_bitMask0, tmp4_local0, tmp5_local1, tmp6_local2, tmp7_local3, tmp8_local4, tmp9_local5, tmp10_local6, tmp11_local7, tmp12_local8, null);
  };
  protoOf(ProgramDocument$$serializer).sf = function () {
    return this.n1d_1;
  };
  protoOf(ProgramDocument$$serializer).sq = function () {
    var tmp0_cached = ProgramDocument$Companion$getInstance().m1d_1;
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [IntSerializer$getInstance(), LongSerializer$getInstance(), ProgramDto$$serializer$getInstance(), tmp0_cached[3].a2(), tmp0_cached[4].a2(), tmp0_cached[5].a2(), tmp0_cached[6].a2(), tmp0_cached[7].a2(), get_nullable(EditMarker$$serializer$getInstance())];
  };
  function ProgramDocument$ProgramDocument_init_$Init$(seen0, formatVersion, exportedAt, program, slots, templates, templateExercises, templateSets, exercises, edit, serializationConstructorMarker, $this) {
    ProgramDocument$static_init();
    if (!(7 === (7 & seen0))) {
      throwMissingFieldException(seen0, 7, ProgramDocument$$serializer$getInstance().n1d_1);
    }
    $this.p1d_1 = formatVersion;
    $this.q1d_1 = exportedAt;
    $this.r1d_1 = program;
    if (0 === (seen0 & 8))
      $this.s1d_1 = emptyList();
    else
      $this.s1d_1 = slots;
    if (0 === (seen0 & 16))
      $this.t1d_1 = emptyList();
    else
      $this.t1d_1 = templates;
    if (0 === (seen0 & 32))
      $this.u1d_1 = emptyList();
    else
      $this.u1d_1 = templateExercises;
    if (0 === (seen0 & 64))
      $this.v1d_1 = emptyList();
    else
      $this.v1d_1 = templateSets;
    if (0 === (seen0 & 128))
      $this.w1d_1 = emptyList();
    else
      $this.w1d_1 = exercises;
    if (0 === (seen0 & 256))
      $this.x1d_1 = null;
    else
      $this.x1d_1 = edit;
    return $this;
  }
  function ProgramDocument$ProgramDocument_init_$Create$(seen0, formatVersion, exportedAt, program, slots, templates, templateExercises, templateSets, exercises, edit, serializationConstructorMarker) {
    return ProgramDocument$ProgramDocument_init_$Init$(seen0, formatVersion, exportedAt, program, slots, templates, templateExercises, templateSets, exercises, edit, serializationConstructorMarker, objectCreate(protoOf(ProgramDocument)));
  }
  function ProgramDocument(formatVersion, exportedAt, program, slots, templates, templateExercises, templateSets, exercises, edit) {
    ProgramDocument$Companion$getInstance();
    slots = slots === VOID ? emptyList() : slots;
    templates = templates === VOID ? emptyList() : templates;
    templateExercises = templateExercises === VOID ? emptyList() : templateExercises;
    templateSets = templateSets === VOID ? emptyList() : templateSets;
    exercises = exercises === VOID ? emptyList() : exercises;
    edit = edit === VOID ? null : edit;
    ProgramDocument$static_init();
    this.p1d_1 = formatVersion;
    this.q1d_1 = exportedAt;
    this.r1d_1 = program;
    this.s1d_1 = slots;
    this.t1d_1 = templates;
    this.u1d_1 = templateExercises;
    this.v1d_1 = templateSets;
    this.w1d_1 = exercises;
    this.x1d_1 = edit;
  }
  protoOf(ProgramDocument).toString = function () {
    return 'ProgramDocument(' + 'formatVersion=' + this.p1d_1 + ', ' + 'exportedAt=' + this.q1d_1.toString() + ', ' + 'program=' + this.r1d_1.toString() + ', ' + 'slots=' + toString(this.s1d_1) + ', ' + 'templates=' + toString(this.t1d_1) + ', ' + 'templateExercises=' + toString(this.u1d_1) + ', ' + 'templateSets=' + toString(this.v1d_1) + ', ' + 'exercises=' + toString(this.w1d_1) + ', ' + 'edit=' + toString_0(this.x1d_1) + ')';
  };
  protoOf(ProgramDocument).hashCode = function () {
    var result = this.p1d_1;
    result = imul(result, 31) + this.q1d_1.hashCode() | 0;
    result = imul(result, 31) + this.r1d_1.hashCode() | 0;
    result = imul(result, 31) + hashCode(this.s1d_1) | 0;
    result = imul(result, 31) + hashCode(this.t1d_1) | 0;
    result = imul(result, 31) + hashCode(this.u1d_1) | 0;
    result = imul(result, 31) + hashCode(this.v1d_1) | 0;
    result = imul(result, 31) + hashCode(this.w1d_1) | 0;
    result = imul(result, 31) + (this.x1d_1 == null ? 0 : this.x1d_1.hashCode()) | 0;
    return result;
  };
  protoOf(ProgramDocument).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof ProgramDocument))
      return false;
    if (!(this.p1d_1 === other.p1d_1))
      return false;
    if (!equalsLong(this.q1d_1, other.q1d_1))
      return false;
    if (!this.r1d_1.equals(other.r1d_1))
      return false;
    if (!equals(this.s1d_1, other.s1d_1))
      return false;
    if (!equals(this.t1d_1, other.t1d_1))
      return false;
    if (!equals(this.u1d_1, other.u1d_1))
      return false;
    if (!equals(this.v1d_1, other.v1d_1))
      return false;
    if (!equals(this.w1d_1, other.w1d_1))
      return false;
    if (!equals(this.x1d_1, other.x1d_1))
      return false;
    return true;
  };
  var EditMarker$$serializer$instance;
  function EditMarker$$serializer$getInstance() {
    if (EditMarker$$serializer$instance == null)
      new EditMarker$$serializer();
    return EditMarker$$serializer$instance;
  }
  function EditMarker$$serializer() {
    EditMarker$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.EditMarker', this, 1);
    tmp0_serialDesc.dq('baseExportedAt', false);
    this.y1d_1 = tmp0_serialDesc;
  }
  protoOf(EditMarker$$serializer).z1d = function (encoder, value) {
    var tmp0_desc = this.y1d_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    tmp1_output.fk(tmp0_desc, 0, value.a1e_1);
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(EditMarker$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.z1d(encoder, tmp instanceof EditMarker ? tmp : THROW_CCE());
  };
  protoOf(EditMarker$$serializer).uf = function (decoder) {
    var tmp0_desc = this.y1d_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = new Long(0, 0);
    var tmp5_input = decoder.ui(tmp0_desc);
    if (tmp5_input.kj()) {
      tmp4_local0 = tmp5_input.aj(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp5_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp5_input.aj(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp5_input.vi(tmp0_desc);
    return EditMarker$EditMarker_init_$Create$(tmp3_bitMask0, tmp4_local0, null);
  };
  protoOf(EditMarker$$serializer).sf = function () {
    return this.y1d_1;
  };
  protoOf(EditMarker$$serializer).sq = function () {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [LongSerializer$getInstance()];
  };
  function EditMarker$EditMarker_init_$Init$(seen0, baseExportedAt, serializationConstructorMarker, $this) {
    if (!(1 === (1 & seen0))) {
      throwMissingFieldException(seen0, 1, EditMarker$$serializer$getInstance().y1d_1);
    }
    $this.a1e_1 = baseExportedAt;
    return $this;
  }
  function EditMarker$EditMarker_init_$Create$(seen0, baseExportedAt, serializationConstructorMarker) {
    return EditMarker$EditMarker_init_$Init$(seen0, baseExportedAt, serializationConstructorMarker, objectCreate(protoOf(EditMarker)));
  }
  function EditMarker() {
  }
  protoOf(EditMarker).toString = function () {
    return 'EditMarker(' + 'baseExportedAt=' + this.a1e_1.toString() + ')';
  };
  protoOf(EditMarker).hashCode = function () {
    return this.a1e_1.hashCode();
  };
  protoOf(EditMarker).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof EditMarker))
      return false;
    if (!equalsLong(this.a1e_1, other.a1e_1))
      return false;
    return true;
  };
  var ProgramDto$Companion$instance;
  function ProgramDto$Companion$getInstance() {
    ProgramDto$static_init();
    return ProgramDto$Companion$instance;
  }
  function ProgramDto$Companion$ProgramDto$Companion$$childSerializers$_anonymous__bgk4um() {
    return ProgramKind$Companion$getInstance().g12();
  }
  var ProgramDto$$serializer$instance;
  function ProgramDto$$serializer$getInstance() {
    if (ProgramDto$$serializer$instance == null)
      new ProgramDto$$serializer();
    return ProgramDto$$serializer$instance;
  }
  var ProgramDto$static_init_state;
  function ProgramDto$static_init() {
    var state = ProgramDto$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ProgramDto);
    }
    ProgramDto$static_init_state = 0;
    try {
      if (ProgramDto$Companion$instance == null)
        new ProgramDto$Companion();
    } catch ($p) {
      var reason = $p;
      ProgramDto$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function ProgramDto$Companion() {
    ProgramDto$Companion$instance = this;
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    this.c1e_1 = [null, null, null, null, lazy(tmp, ProgramDto$Companion$ProgramDto$Companion$$childSerializers$_anonymous__bgk4um), null, null, null, null];
  }
  function ProgramDto$$serializer() {
    ProgramDto$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.ProgramDto', this, 9);
    tmp0_serialDesc.dq('id', false);
    tmp0_serialDesc.dq('name', false);
    tmp0_serialDesc.dq('isActive', true);
    tmp0_serialDesc.dq('position', true);
    tmp0_serialDesc.dq('kind', true);
    tmp0_serialDesc.dq('startDate', true);
    tmp0_serialDesc.dq('createdAt', false);
    tmp0_serialDesc.dq('updatedAt', false);
    tmp0_serialDesc.dq('deletedAt', true);
    this.d1e_1 = tmp0_serialDesc;
  }
  protoOf(ProgramDto$$serializer).e1e = function (encoder, value) {
    var tmp0_desc = this.d1e_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    var tmp2_cached = ProgramDto$Companion$getInstance().c1e_1;
    tmp1_output.jk(tmp0_desc, 0, value.f1e_1);
    tmp1_output.jk(tmp0_desc, 1, value.g1e_1);
    if (tmp1_output.rk(tmp0_desc, 2) ? true : !(value.h1e_1 === false)) {
      tmp1_output.bk(tmp0_desc, 2, value.h1e_1);
    }
    if (tmp1_output.rk(tmp0_desc, 3) ? true : !(value.i1e_1 === 0)) {
      tmp1_output.ek(tmp0_desc, 3, value.i1e_1);
    }
    if (tmp1_output.rk(tmp0_desc, 4) ? true : !value.j1e_1.equals(ProgramKind$WEEKLY$getInstance())) {
      tmp1_output.lk(tmp0_desc, 4, tmp2_cached[4].a2(), value.j1e_1);
    }
    if (tmp1_output.rk(tmp0_desc, 5) ? true : !(value.k1e_1 == null)) {
      tmp1_output.nk(tmp0_desc, 5, LongSerializer$getInstance(), value.k1e_1);
    }
    tmp1_output.fk(tmp0_desc, 6, value.l1e_1);
    tmp1_output.fk(tmp0_desc, 7, value.m1e_1);
    if (tmp1_output.rk(tmp0_desc, 8) ? true : !(value.n1e_1 == null)) {
      tmp1_output.nk(tmp0_desc, 8, LongSerializer$getInstance(), value.n1e_1);
    }
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(ProgramDto$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.e1e(encoder, tmp instanceof ProgramDto ? tmp : THROW_CCE());
  };
  protoOf(ProgramDto$$serializer).uf = function (decoder) {
    var tmp0_desc = this.d1e_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = null;
    var tmp5_local1 = null;
    var tmp6_local2 = false;
    var tmp7_local3 = 0;
    var tmp8_local4 = null;
    var tmp9_local5 = null;
    var tmp10_local6 = new Long(0, 0);
    var tmp11_local7 = new Long(0, 0);
    var tmp12_local8 = null;
    var tmp13_input = decoder.ui(tmp0_desc);
    var tmp14_cached = ProgramDto$Companion$getInstance().c1e_1;
    if (tmp13_input.kj()) {
      tmp4_local0 = tmp13_input.ej(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
      tmp5_local1 = tmp13_input.ej(tmp0_desc, 1);
      tmp3_bitMask0 = tmp3_bitMask0 | 2;
      tmp6_local2 = tmp13_input.wi(tmp0_desc, 2);
      tmp3_bitMask0 = tmp3_bitMask0 | 4;
      tmp7_local3 = tmp13_input.zi(tmp0_desc, 3);
      tmp3_bitMask0 = tmp3_bitMask0 | 8;
      tmp8_local4 = tmp13_input.gj(tmp0_desc, 4, tmp14_cached[4].a2(), tmp8_local4);
      tmp3_bitMask0 = tmp3_bitMask0 | 16;
      tmp9_local5 = tmp13_input.ij(tmp0_desc, 5, LongSerializer$getInstance(), tmp9_local5);
      tmp3_bitMask0 = tmp3_bitMask0 | 32;
      tmp10_local6 = tmp13_input.aj(tmp0_desc, 6);
      tmp3_bitMask0 = tmp3_bitMask0 | 64;
      tmp11_local7 = tmp13_input.aj(tmp0_desc, 7);
      tmp3_bitMask0 = tmp3_bitMask0 | 128;
      tmp12_local8 = tmp13_input.ij(tmp0_desc, 8, LongSerializer$getInstance(), tmp12_local8);
      tmp3_bitMask0 = tmp3_bitMask0 | 256;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp13_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp13_input.ej(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          case 1:
            tmp5_local1 = tmp13_input.ej(tmp0_desc, 1);
            tmp3_bitMask0 = tmp3_bitMask0 | 2;
            break;
          case 2:
            tmp6_local2 = tmp13_input.wi(tmp0_desc, 2);
            tmp3_bitMask0 = tmp3_bitMask0 | 4;
            break;
          case 3:
            tmp7_local3 = tmp13_input.zi(tmp0_desc, 3);
            tmp3_bitMask0 = tmp3_bitMask0 | 8;
            break;
          case 4:
            tmp8_local4 = tmp13_input.gj(tmp0_desc, 4, tmp14_cached[4].a2(), tmp8_local4);
            tmp3_bitMask0 = tmp3_bitMask0 | 16;
            break;
          case 5:
            tmp9_local5 = tmp13_input.ij(tmp0_desc, 5, LongSerializer$getInstance(), tmp9_local5);
            tmp3_bitMask0 = tmp3_bitMask0 | 32;
            break;
          case 6:
            tmp10_local6 = tmp13_input.aj(tmp0_desc, 6);
            tmp3_bitMask0 = tmp3_bitMask0 | 64;
            break;
          case 7:
            tmp11_local7 = tmp13_input.aj(tmp0_desc, 7);
            tmp3_bitMask0 = tmp3_bitMask0 | 128;
            break;
          case 8:
            tmp12_local8 = tmp13_input.ij(tmp0_desc, 8, LongSerializer$getInstance(), tmp12_local8);
            tmp3_bitMask0 = tmp3_bitMask0 | 256;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp13_input.vi(tmp0_desc);
    return ProgramDto$ProgramDto_init_$Create$(tmp3_bitMask0, tmp4_local0, tmp5_local1, tmp6_local2, tmp7_local3, tmp8_local4, tmp9_local5, tmp10_local6, tmp11_local7, tmp12_local8, null);
  };
  protoOf(ProgramDto$$serializer).sf = function () {
    return this.d1e_1;
  };
  protoOf(ProgramDto$$serializer).sq = function () {
    var tmp0_cached = ProgramDto$Companion$getInstance().c1e_1;
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [StringSerializer$getInstance(), StringSerializer$getInstance(), BooleanSerializer$getInstance(), IntSerializer$getInstance(), tmp0_cached[4].a2(), get_nullable(LongSerializer$getInstance()), LongSerializer$getInstance(), LongSerializer$getInstance(), get_nullable(LongSerializer$getInstance())];
  };
  function ProgramDto$ProgramDto_init_$Init$(seen0, id, name, isActive, position, kind, startDate, createdAt, updatedAt, deletedAt, serializationConstructorMarker, $this) {
    ProgramDto$static_init();
    if (!(195 === (195 & seen0))) {
      throwMissingFieldException(seen0, 195, ProgramDto$$serializer$getInstance().d1e_1);
    }
    $this.f1e_1 = id;
    $this.g1e_1 = name;
    if (0 === (seen0 & 4))
      $this.h1e_1 = false;
    else
      $this.h1e_1 = isActive;
    if (0 === (seen0 & 8))
      $this.i1e_1 = 0;
    else
      $this.i1e_1 = position;
    if (0 === (seen0 & 16))
      $this.j1e_1 = ProgramKind$WEEKLY$getInstance();
    else
      $this.j1e_1 = kind;
    if (0 === (seen0 & 32))
      $this.k1e_1 = null;
    else
      $this.k1e_1 = startDate;
    $this.l1e_1 = createdAt;
    $this.m1e_1 = updatedAt;
    if (0 === (seen0 & 256))
      $this.n1e_1 = null;
    else
      $this.n1e_1 = deletedAt;
    return $this;
  }
  function ProgramDto$ProgramDto_init_$Create$(seen0, id, name, isActive, position, kind, startDate, createdAt, updatedAt, deletedAt, serializationConstructorMarker) {
    return ProgramDto$ProgramDto_init_$Init$(seen0, id, name, isActive, position, kind, startDate, createdAt, updatedAt, deletedAt, serializationConstructorMarker, objectCreate(protoOf(ProgramDto)));
  }
  function ProgramDto(id, name, isActive, position, kind, startDate, createdAt, updatedAt, deletedAt) {
    ProgramDto$Companion$getInstance();
    isActive = isActive === VOID ? false : isActive;
    position = position === VOID ? 0 : position;
    kind = kind === VOID ? ProgramKind$WEEKLY$getInstance() : kind;
    startDate = startDate === VOID ? null : startDate;
    deletedAt = deletedAt === VOID ? null : deletedAt;
    ProgramDto$static_init();
    this.f1e_1 = id;
    this.g1e_1 = name;
    this.h1e_1 = isActive;
    this.i1e_1 = position;
    this.j1e_1 = kind;
    this.k1e_1 = startDate;
    this.l1e_1 = createdAt;
    this.m1e_1 = updatedAt;
    this.n1e_1 = deletedAt;
  }
  protoOf(ProgramDto).toString = function () {
    return 'ProgramDto(' + 'id=' + this.f1e_1 + ', ' + 'name=' + this.g1e_1 + ', ' + 'isActive=' + this.h1e_1 + ', ' + 'position=' + this.i1e_1 + ', ' + 'kind=' + this.j1e_1.toString() + ', ' + 'startDate=' + toString_0(this.k1e_1) + ', ' + 'createdAt=' + this.l1e_1.toString() + ', ' + 'updatedAt=' + this.m1e_1.toString() + ', ' + 'deletedAt=' + toString_0(this.n1e_1) + ')';
  };
  protoOf(ProgramDto).hashCode = function () {
    var result = getStringHashCode(this.f1e_1);
    result = imul(result, 31) + getStringHashCode(this.g1e_1) | 0;
    result = imul(result, 31) + getBooleanHashCode(this.h1e_1) | 0;
    result = imul(result, 31) + this.i1e_1 | 0;
    result = imul(result, 31) + this.j1e_1.hashCode() | 0;
    result = imul(result, 31) + (this.k1e_1 == null ? 0 : this.k1e_1.hashCode()) | 0;
    result = imul(result, 31) + this.l1e_1.hashCode() | 0;
    result = imul(result, 31) + this.m1e_1.hashCode() | 0;
    result = imul(result, 31) + (this.n1e_1 == null ? 0 : this.n1e_1.hashCode()) | 0;
    return result;
  };
  protoOf(ProgramDto).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof ProgramDto))
      return false;
    if (!(this.f1e_1 === other.f1e_1))
      return false;
    if (!(this.g1e_1 === other.g1e_1))
      return false;
    if (!(this.h1e_1 === other.h1e_1))
      return false;
    if (!(this.i1e_1 === other.i1e_1))
      return false;
    if (!this.j1e_1.equals(other.j1e_1))
      return false;
    if (!equals(this.k1e_1, other.k1e_1))
      return false;
    if (!equalsLong(this.l1e_1, other.l1e_1))
      return false;
    if (!equalsLong(this.m1e_1, other.m1e_1))
      return false;
    if (!equals(this.n1e_1, other.n1e_1))
      return false;
    return true;
  };
  var ProgramKind$Companion$instance;
  function ProgramKind$Companion$getInstance() {
    ProgramKind$static_init();
    return ProgramKind$Companion$instance;
  }
  function ProgramKind$Companion$_get_$cachedSerializer__wncy39($this) {
    return $this.b1e_1.a2();
  }
  function ProgramKind$Companion$ProgramKind$Companion$_anonymous__4g20uz() {
    return createSimpleEnumSerializer('com.example.androidapp.shared.ProgramKind', ProgramKind$values());
  }
  var ProgramKind$static_init_state;
  function ProgramKind$static_init() {
    var state = ProgramKind$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ProgramKind);
    }
    ProgramKind$static_init_state = 0;
    try {
      ProgramKind$WEEKLY$instance = new ProgramKind('WEEKLY', 0);
      ProgramKind$SEQUENCE$instance = new ProgramKind('SEQUENCE', 1);
      if (ProgramKind$Companion$instance == null)
        new ProgramKind$Companion();
    } catch ($p) {
      var reason = $p;
      ProgramKind$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  var ProgramKind$WEEKLY$instance;
  var ProgramKind$SEQUENCE$instance;
  function ProgramKind$values() {
    ProgramKind$static_init();
    return [ProgramKind$WEEKLY$getInstance(), ProgramKind$SEQUENCE$getInstance()];
  }
  function ProgramKind$Companion() {
    ProgramKind$Companion$instance = this;
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    this.b1e_1 = lazy(tmp, ProgramKind$Companion$ProgramKind$Companion$_anonymous__4g20uz);
  }
  protoOf(ProgramKind$Companion).g12 = function () {
    return ProgramKind$Companion$_get_$cachedSerializer__wncy39(this);
  };
  protoOf(ProgramKind$Companion).fr = function (typeParamsSerializers) {
    return this.g12();
  };
  function ProgramKind$WEEKLY$getInstance() {
    ProgramKind$static_init();
    return ProgramKind$WEEKLY$instance;
  }
  function ProgramKind$SEQUENCE$getInstance() {
    ProgramKind$static_init();
    return ProgramKind$SEQUENCE$instance;
  }
  function ProgramKind(name, ordinal) {
    Enum.call(this, name, ordinal);
  }
  var ProgramSlotDto$Companion$instance;
  function ProgramSlotDto$Companion$getInstance() {
    ProgramSlotDto$static_init();
    return ProgramSlotDto$Companion$instance;
  }
  function ProgramSlotDto$Companion$ProgramSlotDto$Companion$$childSerializers$_anonymous__khqib6() {
    return Weekday$Companion$getInstance().g12();
  }
  var ProgramSlotDto$$serializer$instance;
  function ProgramSlotDto$$serializer$getInstance() {
    if (ProgramSlotDto$$serializer$instance == null)
      new ProgramSlotDto$$serializer();
    return ProgramSlotDto$$serializer$instance;
  }
  var ProgramSlotDto$static_init_state;
  function ProgramSlotDto$static_init() {
    var state = ProgramSlotDto$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ProgramSlotDto);
    }
    ProgramSlotDto$static_init_state = 0;
    try {
      if (ProgramSlotDto$Companion$instance == null)
        new ProgramSlotDto$Companion();
    } catch ($p) {
      var reason = $p;
      ProgramSlotDto$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function ProgramSlotDto$Companion() {
    ProgramSlotDto$Companion$instance = this;
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    this.p1e_1 = [null, null, null, null, lazy(tmp, ProgramSlotDto$Companion$ProgramSlotDto$Companion$$childSerializers$_anonymous__khqib6), null, null, null, null];
  }
  function ProgramSlotDto$$serializer() {
    ProgramSlotDto$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.ProgramSlotDto', this, 9);
    tmp0_serialDesc.dq('id', false);
    tmp0_serialDesc.dq('programId', false);
    tmp0_serialDesc.dq('templateId', false);
    tmp0_serialDesc.dq('position', false);
    tmp0_serialDesc.dq('weekday', true);
    tmp0_serialDesc.dq('phaseWeek', true);
    tmp0_serialDesc.dq('createdAt', false);
    tmp0_serialDesc.dq('updatedAt', false);
    tmp0_serialDesc.dq('deletedAt', true);
    this.q1e_1 = tmp0_serialDesc;
  }
  protoOf(ProgramSlotDto$$serializer).r1e = function (encoder, value) {
    var tmp0_desc = this.q1e_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    var tmp2_cached = ProgramSlotDto$Companion$getInstance().p1e_1;
    tmp1_output.jk(tmp0_desc, 0, value.s1e_1);
    tmp1_output.jk(tmp0_desc, 1, value.t1e_1);
    tmp1_output.jk(tmp0_desc, 2, value.u1e_1);
    tmp1_output.ek(tmp0_desc, 3, value.v1e_1);
    if (tmp1_output.rk(tmp0_desc, 4) ? true : !(value.w1e_1 == null)) {
      tmp1_output.nk(tmp0_desc, 4, tmp2_cached[4].a2(), value.w1e_1);
    }
    if (tmp1_output.rk(tmp0_desc, 5) ? true : !(value.x1e_1 == null)) {
      tmp1_output.nk(tmp0_desc, 5, IntSerializer$getInstance(), value.x1e_1);
    }
    tmp1_output.fk(tmp0_desc, 6, value.y1e_1);
    tmp1_output.fk(tmp0_desc, 7, value.z1e_1);
    if (tmp1_output.rk(tmp0_desc, 8) ? true : !(value.a1f_1 == null)) {
      tmp1_output.nk(tmp0_desc, 8, LongSerializer$getInstance(), value.a1f_1);
    }
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(ProgramSlotDto$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.r1e(encoder, tmp instanceof ProgramSlotDto ? tmp : THROW_CCE());
  };
  protoOf(ProgramSlotDto$$serializer).uf = function (decoder) {
    var tmp0_desc = this.q1e_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = null;
    var tmp5_local1 = null;
    var tmp6_local2 = null;
    var tmp7_local3 = 0;
    var tmp8_local4 = null;
    var tmp9_local5 = null;
    var tmp10_local6 = new Long(0, 0);
    var tmp11_local7 = new Long(0, 0);
    var tmp12_local8 = null;
    var tmp13_input = decoder.ui(tmp0_desc);
    var tmp14_cached = ProgramSlotDto$Companion$getInstance().p1e_1;
    if (tmp13_input.kj()) {
      tmp4_local0 = tmp13_input.ej(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
      tmp5_local1 = tmp13_input.ej(tmp0_desc, 1);
      tmp3_bitMask0 = tmp3_bitMask0 | 2;
      tmp6_local2 = tmp13_input.ej(tmp0_desc, 2);
      tmp3_bitMask0 = tmp3_bitMask0 | 4;
      tmp7_local3 = tmp13_input.zi(tmp0_desc, 3);
      tmp3_bitMask0 = tmp3_bitMask0 | 8;
      tmp8_local4 = tmp13_input.ij(tmp0_desc, 4, tmp14_cached[4].a2(), tmp8_local4);
      tmp3_bitMask0 = tmp3_bitMask0 | 16;
      tmp9_local5 = tmp13_input.ij(tmp0_desc, 5, IntSerializer$getInstance(), tmp9_local5);
      tmp3_bitMask0 = tmp3_bitMask0 | 32;
      tmp10_local6 = tmp13_input.aj(tmp0_desc, 6);
      tmp3_bitMask0 = tmp3_bitMask0 | 64;
      tmp11_local7 = tmp13_input.aj(tmp0_desc, 7);
      tmp3_bitMask0 = tmp3_bitMask0 | 128;
      tmp12_local8 = tmp13_input.ij(tmp0_desc, 8, LongSerializer$getInstance(), tmp12_local8);
      tmp3_bitMask0 = tmp3_bitMask0 | 256;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp13_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp13_input.ej(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          case 1:
            tmp5_local1 = tmp13_input.ej(tmp0_desc, 1);
            tmp3_bitMask0 = tmp3_bitMask0 | 2;
            break;
          case 2:
            tmp6_local2 = tmp13_input.ej(tmp0_desc, 2);
            tmp3_bitMask0 = tmp3_bitMask0 | 4;
            break;
          case 3:
            tmp7_local3 = tmp13_input.zi(tmp0_desc, 3);
            tmp3_bitMask0 = tmp3_bitMask0 | 8;
            break;
          case 4:
            tmp8_local4 = tmp13_input.ij(tmp0_desc, 4, tmp14_cached[4].a2(), tmp8_local4);
            tmp3_bitMask0 = tmp3_bitMask0 | 16;
            break;
          case 5:
            tmp9_local5 = tmp13_input.ij(tmp0_desc, 5, IntSerializer$getInstance(), tmp9_local5);
            tmp3_bitMask0 = tmp3_bitMask0 | 32;
            break;
          case 6:
            tmp10_local6 = tmp13_input.aj(tmp0_desc, 6);
            tmp3_bitMask0 = tmp3_bitMask0 | 64;
            break;
          case 7:
            tmp11_local7 = tmp13_input.aj(tmp0_desc, 7);
            tmp3_bitMask0 = tmp3_bitMask0 | 128;
            break;
          case 8:
            tmp12_local8 = tmp13_input.ij(tmp0_desc, 8, LongSerializer$getInstance(), tmp12_local8);
            tmp3_bitMask0 = tmp3_bitMask0 | 256;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp13_input.vi(tmp0_desc);
    return ProgramSlotDto$ProgramSlotDto_init_$Create$(tmp3_bitMask0, tmp4_local0, tmp5_local1, tmp6_local2, tmp7_local3, tmp8_local4, tmp9_local5, tmp10_local6, tmp11_local7, tmp12_local8, null);
  };
  protoOf(ProgramSlotDto$$serializer).sf = function () {
    return this.q1e_1;
  };
  protoOf(ProgramSlotDto$$serializer).sq = function () {
    var tmp0_cached = ProgramSlotDto$Companion$getInstance().p1e_1;
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [StringSerializer$getInstance(), StringSerializer$getInstance(), StringSerializer$getInstance(), IntSerializer$getInstance(), get_nullable(tmp0_cached[4].a2()), get_nullable(IntSerializer$getInstance()), LongSerializer$getInstance(), LongSerializer$getInstance(), get_nullable(LongSerializer$getInstance())];
  };
  function ProgramSlotDto$ProgramSlotDto_init_$Init$(seen0, id, programId, templateId, position, weekday, phaseWeek, createdAt, updatedAt, deletedAt, serializationConstructorMarker, $this) {
    ProgramSlotDto$static_init();
    if (!(207 === (207 & seen0))) {
      throwMissingFieldException(seen0, 207, ProgramSlotDto$$serializer$getInstance().q1e_1);
    }
    $this.s1e_1 = id;
    $this.t1e_1 = programId;
    $this.u1e_1 = templateId;
    $this.v1e_1 = position;
    if (0 === (seen0 & 16))
      $this.w1e_1 = null;
    else
      $this.w1e_1 = weekday;
    if (0 === (seen0 & 32))
      $this.x1e_1 = null;
    else
      $this.x1e_1 = phaseWeek;
    $this.y1e_1 = createdAt;
    $this.z1e_1 = updatedAt;
    if (0 === (seen0 & 256))
      $this.a1f_1 = null;
    else
      $this.a1f_1 = deletedAt;
    return $this;
  }
  function ProgramSlotDto$ProgramSlotDto_init_$Create$(seen0, id, programId, templateId, position, weekday, phaseWeek, createdAt, updatedAt, deletedAt, serializationConstructorMarker) {
    return ProgramSlotDto$ProgramSlotDto_init_$Init$(seen0, id, programId, templateId, position, weekday, phaseWeek, createdAt, updatedAt, deletedAt, serializationConstructorMarker, objectCreate(protoOf(ProgramSlotDto)));
  }
  function ProgramSlotDto(id, programId, templateId, position, weekday, phaseWeek, createdAt, updatedAt, deletedAt) {
    ProgramSlotDto$Companion$getInstance();
    weekday = weekday === VOID ? null : weekday;
    phaseWeek = phaseWeek === VOID ? null : phaseWeek;
    deletedAt = deletedAt === VOID ? null : deletedAt;
    ProgramSlotDto$static_init();
    this.s1e_1 = id;
    this.t1e_1 = programId;
    this.u1e_1 = templateId;
    this.v1e_1 = position;
    this.w1e_1 = weekday;
    this.x1e_1 = phaseWeek;
    this.y1e_1 = createdAt;
    this.z1e_1 = updatedAt;
    this.a1f_1 = deletedAt;
  }
  protoOf(ProgramSlotDto).toString = function () {
    return 'ProgramSlotDto(' + 'id=' + this.s1e_1 + ', ' + 'programId=' + this.t1e_1 + ', ' + 'templateId=' + this.u1e_1 + ', ' + 'position=' + this.v1e_1 + ', ' + 'weekday=' + toString_0(this.w1e_1) + ', ' + 'phaseWeek=' + this.x1e_1 + ', ' + 'createdAt=' + this.y1e_1.toString() + ', ' + 'updatedAt=' + this.z1e_1.toString() + ', ' + 'deletedAt=' + toString_0(this.a1f_1) + ')';
  };
  protoOf(ProgramSlotDto).hashCode = function () {
    var result = getStringHashCode(this.s1e_1);
    result = imul(result, 31) + getStringHashCode(this.t1e_1) | 0;
    result = imul(result, 31) + getStringHashCode(this.u1e_1) | 0;
    result = imul(result, 31) + this.v1e_1 | 0;
    result = imul(result, 31) + (this.w1e_1 == null ? 0 : this.w1e_1.hashCode()) | 0;
    result = imul(result, 31) + (this.x1e_1 == null ? 0 : this.x1e_1) | 0;
    result = imul(result, 31) + this.y1e_1.hashCode() | 0;
    result = imul(result, 31) + this.z1e_1.hashCode() | 0;
    result = imul(result, 31) + (this.a1f_1 == null ? 0 : this.a1f_1.hashCode()) | 0;
    return result;
  };
  protoOf(ProgramSlotDto).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof ProgramSlotDto))
      return false;
    if (!(this.s1e_1 === other.s1e_1))
      return false;
    if (!(this.t1e_1 === other.t1e_1))
      return false;
    if (!(this.u1e_1 === other.u1e_1))
      return false;
    if (!(this.v1e_1 === other.v1e_1))
      return false;
    if (!equals(this.w1e_1, other.w1e_1))
      return false;
    if (!(this.x1e_1 == other.x1e_1))
      return false;
    if (!equalsLong(this.y1e_1, other.y1e_1))
      return false;
    if (!equalsLong(this.z1e_1, other.z1e_1))
      return false;
    if (!equals(this.a1f_1, other.a1f_1))
      return false;
    return true;
  };
  var TemplateDto$$serializer$instance;
  function TemplateDto$$serializer$getInstance() {
    if (TemplateDto$$serializer$instance == null)
      new TemplateDto$$serializer();
    return TemplateDto$$serializer$instance;
  }
  function TemplateDto$$serializer() {
    TemplateDto$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.TemplateDto', this, 6);
    tmp0_serialDesc.dq('id', false);
    tmp0_serialDesc.dq('name', false);
    tmp0_serialDesc.dq('versionOf', true);
    tmp0_serialDesc.dq('createdAt', false);
    tmp0_serialDesc.dq('updatedAt', false);
    tmp0_serialDesc.dq('deletedAt', true);
    this.b1f_1 = tmp0_serialDesc;
  }
  protoOf(TemplateDto$$serializer).c1f = function (encoder, value) {
    var tmp0_desc = this.b1f_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    tmp1_output.jk(tmp0_desc, 0, value.d1f_1);
    tmp1_output.jk(tmp0_desc, 1, value.e1f_1);
    if (tmp1_output.rk(tmp0_desc, 2) ? true : !(value.f1f_1 == null)) {
      tmp1_output.nk(tmp0_desc, 2, StringSerializer$getInstance(), value.f1f_1);
    }
    tmp1_output.fk(tmp0_desc, 3, value.g1f_1);
    tmp1_output.fk(tmp0_desc, 4, value.h1f_1);
    if (tmp1_output.rk(tmp0_desc, 5) ? true : !(value.i1f_1 == null)) {
      tmp1_output.nk(tmp0_desc, 5, LongSerializer$getInstance(), value.i1f_1);
    }
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(TemplateDto$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.c1f(encoder, tmp instanceof TemplateDto ? tmp : THROW_CCE());
  };
  protoOf(TemplateDto$$serializer).uf = function (decoder) {
    var tmp0_desc = this.b1f_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = null;
    var tmp5_local1 = null;
    var tmp6_local2 = null;
    var tmp7_local3 = new Long(0, 0);
    var tmp8_local4 = new Long(0, 0);
    var tmp9_local5 = null;
    var tmp10_input = decoder.ui(tmp0_desc);
    if (tmp10_input.kj()) {
      tmp4_local0 = tmp10_input.ej(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
      tmp5_local1 = tmp10_input.ej(tmp0_desc, 1);
      tmp3_bitMask0 = tmp3_bitMask0 | 2;
      tmp6_local2 = tmp10_input.ij(tmp0_desc, 2, StringSerializer$getInstance(), tmp6_local2);
      tmp3_bitMask0 = tmp3_bitMask0 | 4;
      tmp7_local3 = tmp10_input.aj(tmp0_desc, 3);
      tmp3_bitMask0 = tmp3_bitMask0 | 8;
      tmp8_local4 = tmp10_input.aj(tmp0_desc, 4);
      tmp3_bitMask0 = tmp3_bitMask0 | 16;
      tmp9_local5 = tmp10_input.ij(tmp0_desc, 5, LongSerializer$getInstance(), tmp9_local5);
      tmp3_bitMask0 = tmp3_bitMask0 | 32;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp10_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp10_input.ej(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          case 1:
            tmp5_local1 = tmp10_input.ej(tmp0_desc, 1);
            tmp3_bitMask0 = tmp3_bitMask0 | 2;
            break;
          case 2:
            tmp6_local2 = tmp10_input.ij(tmp0_desc, 2, StringSerializer$getInstance(), tmp6_local2);
            tmp3_bitMask0 = tmp3_bitMask0 | 4;
            break;
          case 3:
            tmp7_local3 = tmp10_input.aj(tmp0_desc, 3);
            tmp3_bitMask0 = tmp3_bitMask0 | 8;
            break;
          case 4:
            tmp8_local4 = tmp10_input.aj(tmp0_desc, 4);
            tmp3_bitMask0 = tmp3_bitMask0 | 16;
            break;
          case 5:
            tmp9_local5 = tmp10_input.ij(tmp0_desc, 5, LongSerializer$getInstance(), tmp9_local5);
            tmp3_bitMask0 = tmp3_bitMask0 | 32;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp10_input.vi(tmp0_desc);
    return TemplateDto$TemplateDto_init_$Create$(tmp3_bitMask0, tmp4_local0, tmp5_local1, tmp6_local2, tmp7_local3, tmp8_local4, tmp9_local5, null);
  };
  protoOf(TemplateDto$$serializer).sf = function () {
    return this.b1f_1;
  };
  protoOf(TemplateDto$$serializer).sq = function () {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [StringSerializer$getInstance(), StringSerializer$getInstance(), get_nullable(StringSerializer$getInstance()), LongSerializer$getInstance(), LongSerializer$getInstance(), get_nullable(LongSerializer$getInstance())];
  };
  function TemplateDto$TemplateDto_init_$Init$(seen0, id, name, versionOf, createdAt, updatedAt, deletedAt, serializationConstructorMarker, $this) {
    if (!(27 === (27 & seen0))) {
      throwMissingFieldException(seen0, 27, TemplateDto$$serializer$getInstance().b1f_1);
    }
    $this.d1f_1 = id;
    $this.e1f_1 = name;
    if (0 === (seen0 & 4))
      $this.f1f_1 = null;
    else
      $this.f1f_1 = versionOf;
    $this.g1f_1 = createdAt;
    $this.h1f_1 = updatedAt;
    if (0 === (seen0 & 32))
      $this.i1f_1 = null;
    else
      $this.i1f_1 = deletedAt;
    return $this;
  }
  function TemplateDto$TemplateDto_init_$Create$(seen0, id, name, versionOf, createdAt, updatedAt, deletedAt, serializationConstructorMarker) {
    return TemplateDto$TemplateDto_init_$Init$(seen0, id, name, versionOf, createdAt, updatedAt, deletedAt, serializationConstructorMarker, objectCreate(protoOf(TemplateDto)));
  }
  function TemplateDto() {
  }
  protoOf(TemplateDto).toString = function () {
    return 'TemplateDto(' + 'id=' + this.d1f_1 + ', ' + 'name=' + this.e1f_1 + ', ' + 'versionOf=' + this.f1f_1 + ', ' + 'createdAt=' + this.g1f_1.toString() + ', ' + 'updatedAt=' + this.h1f_1.toString() + ', ' + 'deletedAt=' + toString_0(this.i1f_1) + ')';
  };
  protoOf(TemplateDto).hashCode = function () {
    var result = getStringHashCode(this.d1f_1);
    result = imul(result, 31) + getStringHashCode(this.e1f_1) | 0;
    result = imul(result, 31) + (this.f1f_1 == null ? 0 : getStringHashCode(this.f1f_1)) | 0;
    result = imul(result, 31) + this.g1f_1.hashCode() | 0;
    result = imul(result, 31) + this.h1f_1.hashCode() | 0;
    result = imul(result, 31) + (this.i1f_1 == null ? 0 : this.i1f_1.hashCode()) | 0;
    return result;
  };
  protoOf(TemplateDto).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof TemplateDto))
      return false;
    if (!(this.d1f_1 === other.d1f_1))
      return false;
    if (!(this.e1f_1 === other.e1f_1))
      return false;
    if (!(this.f1f_1 == other.f1f_1))
      return false;
    if (!equalsLong(this.g1f_1, other.g1f_1))
      return false;
    if (!equalsLong(this.h1f_1, other.h1f_1))
      return false;
    if (!equals(this.i1f_1, other.i1f_1))
      return false;
    return true;
  };
  var TemplateExerciseDto$$serializer$instance;
  function TemplateExerciseDto$$serializer$getInstance() {
    if (TemplateExerciseDto$$serializer$instance == null)
      new TemplateExerciseDto$$serializer();
    return TemplateExerciseDto$$serializer$instance;
  }
  function TemplateExerciseDto$$serializer() {
    TemplateExerciseDto$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.TemplateExerciseDto', this, 11);
    tmp0_serialDesc.dq('id', false);
    tmp0_serialDesc.dq('templateId', false);
    tmp0_serialDesc.dq('exerciseId', false);
    tmp0_serialDesc.dq('position', false);
    tmp0_serialDesc.dq('restSeconds', true);
    tmp0_serialDesc.dq('techniqueNote', true);
    tmp0_serialDesc.dq('targetRpeHalves', true);
    tmp0_serialDesc.dq('supersetGroup', true);
    tmp0_serialDesc.dq('createdAt', false);
    tmp0_serialDesc.dq('updatedAt', false);
    tmp0_serialDesc.dq('deletedAt', true);
    this.j1f_1 = tmp0_serialDesc;
  }
  protoOf(TemplateExerciseDto$$serializer).k1f = function (encoder, value) {
    var tmp0_desc = this.j1f_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    tmp1_output.jk(tmp0_desc, 0, value.l1f_1);
    tmp1_output.jk(tmp0_desc, 1, value.m1f_1);
    tmp1_output.jk(tmp0_desc, 2, value.n1f_1);
    tmp1_output.ek(tmp0_desc, 3, value.o1f_1);
    if (tmp1_output.rk(tmp0_desc, 4) ? true : !(value.p1f_1 == null)) {
      tmp1_output.nk(tmp0_desc, 4, IntSerializer$getInstance(), value.p1f_1);
    }
    if (tmp1_output.rk(tmp0_desc, 5) ? true : !(value.q1f_1 == null)) {
      tmp1_output.nk(tmp0_desc, 5, StringSerializer$getInstance(), value.q1f_1);
    }
    if (tmp1_output.rk(tmp0_desc, 6) ? true : !(value.r1f_1 == null)) {
      tmp1_output.nk(tmp0_desc, 6, IntSerializer$getInstance(), value.r1f_1);
    }
    if (tmp1_output.rk(tmp0_desc, 7) ? true : !(value.s1f_1 == null)) {
      tmp1_output.nk(tmp0_desc, 7, IntSerializer$getInstance(), value.s1f_1);
    }
    tmp1_output.fk(tmp0_desc, 8, value.t1f_1);
    tmp1_output.fk(tmp0_desc, 9, value.u1f_1);
    if (tmp1_output.rk(tmp0_desc, 10) ? true : !(value.v1f_1 == null)) {
      tmp1_output.nk(tmp0_desc, 10, LongSerializer$getInstance(), value.v1f_1);
    }
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(TemplateExerciseDto$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.k1f(encoder, tmp instanceof TemplateExerciseDto ? tmp : THROW_CCE());
  };
  protoOf(TemplateExerciseDto$$serializer).uf = function (decoder) {
    var tmp0_desc = this.j1f_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = null;
    var tmp5_local1 = null;
    var tmp6_local2 = null;
    var tmp7_local3 = 0;
    var tmp8_local4 = null;
    var tmp9_local5 = null;
    var tmp10_local6 = null;
    var tmp11_local7 = null;
    var tmp12_local8 = new Long(0, 0);
    var tmp13_local9 = new Long(0, 0);
    var tmp14_local10 = null;
    var tmp15_input = decoder.ui(tmp0_desc);
    if (tmp15_input.kj()) {
      tmp4_local0 = tmp15_input.ej(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
      tmp5_local1 = tmp15_input.ej(tmp0_desc, 1);
      tmp3_bitMask0 = tmp3_bitMask0 | 2;
      tmp6_local2 = tmp15_input.ej(tmp0_desc, 2);
      tmp3_bitMask0 = tmp3_bitMask0 | 4;
      tmp7_local3 = tmp15_input.zi(tmp0_desc, 3);
      tmp3_bitMask0 = tmp3_bitMask0 | 8;
      tmp8_local4 = tmp15_input.ij(tmp0_desc, 4, IntSerializer$getInstance(), tmp8_local4);
      tmp3_bitMask0 = tmp3_bitMask0 | 16;
      tmp9_local5 = tmp15_input.ij(tmp0_desc, 5, StringSerializer$getInstance(), tmp9_local5);
      tmp3_bitMask0 = tmp3_bitMask0 | 32;
      tmp10_local6 = tmp15_input.ij(tmp0_desc, 6, IntSerializer$getInstance(), tmp10_local6);
      tmp3_bitMask0 = tmp3_bitMask0 | 64;
      tmp11_local7 = tmp15_input.ij(tmp0_desc, 7, IntSerializer$getInstance(), tmp11_local7);
      tmp3_bitMask0 = tmp3_bitMask0 | 128;
      tmp12_local8 = tmp15_input.aj(tmp0_desc, 8);
      tmp3_bitMask0 = tmp3_bitMask0 | 256;
      tmp13_local9 = tmp15_input.aj(tmp0_desc, 9);
      tmp3_bitMask0 = tmp3_bitMask0 | 512;
      tmp14_local10 = tmp15_input.ij(tmp0_desc, 10, LongSerializer$getInstance(), tmp14_local10);
      tmp3_bitMask0 = tmp3_bitMask0 | 1024;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp15_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp15_input.ej(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          case 1:
            tmp5_local1 = tmp15_input.ej(tmp0_desc, 1);
            tmp3_bitMask0 = tmp3_bitMask0 | 2;
            break;
          case 2:
            tmp6_local2 = tmp15_input.ej(tmp0_desc, 2);
            tmp3_bitMask0 = tmp3_bitMask0 | 4;
            break;
          case 3:
            tmp7_local3 = tmp15_input.zi(tmp0_desc, 3);
            tmp3_bitMask0 = tmp3_bitMask0 | 8;
            break;
          case 4:
            tmp8_local4 = tmp15_input.ij(tmp0_desc, 4, IntSerializer$getInstance(), tmp8_local4);
            tmp3_bitMask0 = tmp3_bitMask0 | 16;
            break;
          case 5:
            tmp9_local5 = tmp15_input.ij(tmp0_desc, 5, StringSerializer$getInstance(), tmp9_local5);
            tmp3_bitMask0 = tmp3_bitMask0 | 32;
            break;
          case 6:
            tmp10_local6 = tmp15_input.ij(tmp0_desc, 6, IntSerializer$getInstance(), tmp10_local6);
            tmp3_bitMask0 = tmp3_bitMask0 | 64;
            break;
          case 7:
            tmp11_local7 = tmp15_input.ij(tmp0_desc, 7, IntSerializer$getInstance(), tmp11_local7);
            tmp3_bitMask0 = tmp3_bitMask0 | 128;
            break;
          case 8:
            tmp12_local8 = tmp15_input.aj(tmp0_desc, 8);
            tmp3_bitMask0 = tmp3_bitMask0 | 256;
            break;
          case 9:
            tmp13_local9 = tmp15_input.aj(tmp0_desc, 9);
            tmp3_bitMask0 = tmp3_bitMask0 | 512;
            break;
          case 10:
            tmp14_local10 = tmp15_input.ij(tmp0_desc, 10, LongSerializer$getInstance(), tmp14_local10);
            tmp3_bitMask0 = tmp3_bitMask0 | 1024;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp15_input.vi(tmp0_desc);
    return TemplateExerciseDto$TemplateExerciseDto_init_$Create$(tmp3_bitMask0, tmp4_local0, tmp5_local1, tmp6_local2, tmp7_local3, tmp8_local4, tmp9_local5, tmp10_local6, tmp11_local7, tmp12_local8, tmp13_local9, tmp14_local10, null);
  };
  protoOf(TemplateExerciseDto$$serializer).sf = function () {
    return this.j1f_1;
  };
  protoOf(TemplateExerciseDto$$serializer).sq = function () {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [StringSerializer$getInstance(), StringSerializer$getInstance(), StringSerializer$getInstance(), IntSerializer$getInstance(), get_nullable(IntSerializer$getInstance()), get_nullable(StringSerializer$getInstance()), get_nullable(IntSerializer$getInstance()), get_nullable(IntSerializer$getInstance()), LongSerializer$getInstance(), LongSerializer$getInstance(), get_nullable(LongSerializer$getInstance())];
  };
  function TemplateExerciseDto$TemplateExerciseDto_init_$Init$(seen0, id, templateId, exerciseId, position, restSeconds, techniqueNote, targetRpeHalves, supersetGroup, createdAt, updatedAt, deletedAt, serializationConstructorMarker, $this) {
    if (!(783 === (783 & seen0))) {
      throwMissingFieldException(seen0, 783, TemplateExerciseDto$$serializer$getInstance().j1f_1);
    }
    $this.l1f_1 = id;
    $this.m1f_1 = templateId;
    $this.n1f_1 = exerciseId;
    $this.o1f_1 = position;
    if (0 === (seen0 & 16))
      $this.p1f_1 = null;
    else
      $this.p1f_1 = restSeconds;
    if (0 === (seen0 & 32))
      $this.q1f_1 = null;
    else
      $this.q1f_1 = techniqueNote;
    if (0 === (seen0 & 64))
      $this.r1f_1 = null;
    else
      $this.r1f_1 = targetRpeHalves;
    if (0 === (seen0 & 128))
      $this.s1f_1 = null;
    else
      $this.s1f_1 = supersetGroup;
    $this.t1f_1 = createdAt;
    $this.u1f_1 = updatedAt;
    if (0 === (seen0 & 1024))
      $this.v1f_1 = null;
    else
      $this.v1f_1 = deletedAt;
    return $this;
  }
  function TemplateExerciseDto$TemplateExerciseDto_init_$Create$(seen0, id, templateId, exerciseId, position, restSeconds, techniqueNote, targetRpeHalves, supersetGroup, createdAt, updatedAt, deletedAt, serializationConstructorMarker) {
    return TemplateExerciseDto$TemplateExerciseDto_init_$Init$(seen0, id, templateId, exerciseId, position, restSeconds, techniqueNote, targetRpeHalves, supersetGroup, createdAt, updatedAt, deletedAt, serializationConstructorMarker, objectCreate(protoOf(TemplateExerciseDto)));
  }
  function TemplateExerciseDto() {
  }
  protoOf(TemplateExerciseDto).toString = function () {
    return 'TemplateExerciseDto(' + 'id=' + this.l1f_1 + ', ' + 'templateId=' + this.m1f_1 + ', ' + 'exerciseId=' + this.n1f_1 + ', ' + 'position=' + this.o1f_1 + ', ' + 'restSeconds=' + this.p1f_1 + ', ' + 'techniqueNote=' + this.q1f_1 + ', ' + 'targetRpeHalves=' + this.r1f_1 + ', ' + 'supersetGroup=' + this.s1f_1 + ', ' + 'createdAt=' + this.t1f_1.toString() + ', ' + 'updatedAt=' + this.u1f_1.toString() + ', ' + 'deletedAt=' + toString_0(this.v1f_1) + ')';
  };
  protoOf(TemplateExerciseDto).hashCode = function () {
    var result = getStringHashCode(this.l1f_1);
    result = imul(result, 31) + getStringHashCode(this.m1f_1) | 0;
    result = imul(result, 31) + getStringHashCode(this.n1f_1) | 0;
    result = imul(result, 31) + this.o1f_1 | 0;
    result = imul(result, 31) + (this.p1f_1 == null ? 0 : this.p1f_1) | 0;
    result = imul(result, 31) + (this.q1f_1 == null ? 0 : getStringHashCode(this.q1f_1)) | 0;
    result = imul(result, 31) + (this.r1f_1 == null ? 0 : this.r1f_1) | 0;
    result = imul(result, 31) + (this.s1f_1 == null ? 0 : this.s1f_1) | 0;
    result = imul(result, 31) + this.t1f_1.hashCode() | 0;
    result = imul(result, 31) + this.u1f_1.hashCode() | 0;
    result = imul(result, 31) + (this.v1f_1 == null ? 0 : this.v1f_1.hashCode()) | 0;
    return result;
  };
  protoOf(TemplateExerciseDto).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof TemplateExerciseDto))
      return false;
    if (!(this.l1f_1 === other.l1f_1))
      return false;
    if (!(this.m1f_1 === other.m1f_1))
      return false;
    if (!(this.n1f_1 === other.n1f_1))
      return false;
    if (!(this.o1f_1 === other.o1f_1))
      return false;
    if (!(this.p1f_1 == other.p1f_1))
      return false;
    if (!(this.q1f_1 == other.q1f_1))
      return false;
    if (!(this.r1f_1 == other.r1f_1))
      return false;
    if (!(this.s1f_1 == other.s1f_1))
      return false;
    if (!equalsLong(this.t1f_1, other.t1f_1))
      return false;
    if (!equalsLong(this.u1f_1, other.u1f_1))
      return false;
    if (!equals(this.v1f_1, other.v1f_1))
      return false;
    return true;
  };
  var TemplateSetDto$Companion$instance;
  function TemplateSetDto$Companion$getInstance() {
    TemplateSetDto$static_init();
    return TemplateSetDto$Companion$instance;
  }
  function TemplateSetDto$Companion$TemplateSetDto$Companion$$childSerializers$_anonymous__kjrery() {
    return ProgramSetRole$Companion$getInstance().g12();
  }
  var TemplateSetDto$$serializer$instance;
  function TemplateSetDto$$serializer$getInstance() {
    if (TemplateSetDto$$serializer$instance == null)
      new TemplateSetDto$$serializer();
    return TemplateSetDto$$serializer$instance;
  }
  var TemplateSetDto$static_init_state;
  function TemplateSetDto$static_init() {
    var state = TemplateSetDto$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(TemplateSetDto);
    }
    TemplateSetDto$static_init_state = 0;
    try {
      if (TemplateSetDto$Companion$instance == null)
        new TemplateSetDto$Companion();
    } catch ($p) {
      var reason = $p;
      TemplateSetDto$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function TemplateSetDto$Companion() {
    TemplateSetDto$Companion$instance = this;
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    this.x1f_1 = [null, null, null, lazy(tmp, TemplateSetDto$Companion$TemplateSetDto$Companion$$childSerializers$_anonymous__kjrery), null, null, null, null, null, null, null, null, null, null, null];
  }
  function TemplateSetDto$$serializer() {
    TemplateSetDto$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.TemplateSetDto', this, 15);
    tmp0_serialDesc.dq('id', false);
    tmp0_serialDesc.dq('templateExerciseId', false);
    tmp0_serialDesc.dq('setIndex', false);
    tmp0_serialDesc.dq('role', false);
    tmp0_serialDesc.dq('targetWeightGrams', true);
    tmp0_serialDesc.dq('targetAssistanceGrams', true);
    tmp0_serialDesc.dq('targetRepsMin', true);
    tmp0_serialDesc.dq('targetRepsMax', true);
    tmp0_serialDesc.dq('targetRepsCurrent', true);
    tmp0_serialDesc.dq('dropValueGrams', true);
    tmp0_serialDesc.dq('targetDurationSeconds', true);
    tmp0_serialDesc.dq('note', true);
    tmp0_serialDesc.dq('createdAt', false);
    tmp0_serialDesc.dq('updatedAt', false);
    tmp0_serialDesc.dq('deletedAt', true);
    this.y1f_1 = tmp0_serialDesc;
  }
  protoOf(TemplateSetDto$$serializer).z1f = function (encoder, value) {
    var tmp0_desc = this.y1f_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    var tmp2_cached = TemplateSetDto$Companion$getInstance().x1f_1;
    tmp1_output.jk(tmp0_desc, 0, value.a1g_1);
    tmp1_output.jk(tmp0_desc, 1, value.b1g_1);
    tmp1_output.ek(tmp0_desc, 2, value.c1g_1);
    tmp1_output.lk(tmp0_desc, 3, tmp2_cached[3].a2(), value.d1g_1);
    if (tmp1_output.rk(tmp0_desc, 4) ? true : !(value.e1g_1 == null)) {
      tmp1_output.nk(tmp0_desc, 4, LongSerializer$getInstance(), value.e1g_1);
    }
    if (tmp1_output.rk(tmp0_desc, 5) ? true : !(value.f1g_1 == null)) {
      tmp1_output.nk(tmp0_desc, 5, LongSerializer$getInstance(), value.f1g_1);
    }
    if (tmp1_output.rk(tmp0_desc, 6) ? true : !(value.g1g_1 == null)) {
      tmp1_output.nk(tmp0_desc, 6, IntSerializer$getInstance(), value.g1g_1);
    }
    if (tmp1_output.rk(tmp0_desc, 7) ? true : !(value.h1g_1 == null)) {
      tmp1_output.nk(tmp0_desc, 7, IntSerializer$getInstance(), value.h1g_1);
    }
    if (tmp1_output.rk(tmp0_desc, 8) ? true : !(value.i1g_1 == null)) {
      tmp1_output.nk(tmp0_desc, 8, IntSerializer$getInstance(), value.i1g_1);
    }
    if (tmp1_output.rk(tmp0_desc, 9) ? true : !(value.j1g_1 == null)) {
      tmp1_output.nk(tmp0_desc, 9, LongSerializer$getInstance(), value.j1g_1);
    }
    if (tmp1_output.rk(tmp0_desc, 10) ? true : !(value.k1g_1 == null)) {
      tmp1_output.nk(tmp0_desc, 10, IntSerializer$getInstance(), value.k1g_1);
    }
    if (tmp1_output.rk(tmp0_desc, 11) ? true : !(value.l1g_1 == null)) {
      tmp1_output.nk(tmp0_desc, 11, StringSerializer$getInstance(), value.l1g_1);
    }
    tmp1_output.fk(tmp0_desc, 12, value.m1g_1);
    tmp1_output.fk(tmp0_desc, 13, value.n1g_1);
    if (tmp1_output.rk(tmp0_desc, 14) ? true : !(value.o1g_1 == null)) {
      tmp1_output.nk(tmp0_desc, 14, LongSerializer$getInstance(), value.o1g_1);
    }
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(TemplateSetDto$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.z1f(encoder, tmp instanceof TemplateSetDto ? tmp : THROW_CCE());
  };
  protoOf(TemplateSetDto$$serializer).uf = function (decoder) {
    var tmp0_desc = this.y1f_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = null;
    var tmp5_local1 = null;
    var tmp6_local2 = 0;
    var tmp7_local3 = null;
    var tmp8_local4 = null;
    var tmp9_local5 = null;
    var tmp10_local6 = null;
    var tmp11_local7 = null;
    var tmp12_local8 = null;
    var tmp13_local9 = null;
    var tmp14_local10 = null;
    var tmp15_local11 = null;
    var tmp16_local12 = new Long(0, 0);
    var tmp17_local13 = new Long(0, 0);
    var tmp18_local14 = null;
    var tmp19_input = decoder.ui(tmp0_desc);
    var tmp20_cached = TemplateSetDto$Companion$getInstance().x1f_1;
    if (tmp19_input.kj()) {
      tmp4_local0 = tmp19_input.ej(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
      tmp5_local1 = tmp19_input.ej(tmp0_desc, 1);
      tmp3_bitMask0 = tmp3_bitMask0 | 2;
      tmp6_local2 = tmp19_input.zi(tmp0_desc, 2);
      tmp3_bitMask0 = tmp3_bitMask0 | 4;
      tmp7_local3 = tmp19_input.gj(tmp0_desc, 3, tmp20_cached[3].a2(), tmp7_local3);
      tmp3_bitMask0 = tmp3_bitMask0 | 8;
      tmp8_local4 = tmp19_input.ij(tmp0_desc, 4, LongSerializer$getInstance(), tmp8_local4);
      tmp3_bitMask0 = tmp3_bitMask0 | 16;
      tmp9_local5 = tmp19_input.ij(tmp0_desc, 5, LongSerializer$getInstance(), tmp9_local5);
      tmp3_bitMask0 = tmp3_bitMask0 | 32;
      tmp10_local6 = tmp19_input.ij(tmp0_desc, 6, IntSerializer$getInstance(), tmp10_local6);
      tmp3_bitMask0 = tmp3_bitMask0 | 64;
      tmp11_local7 = tmp19_input.ij(tmp0_desc, 7, IntSerializer$getInstance(), tmp11_local7);
      tmp3_bitMask0 = tmp3_bitMask0 | 128;
      tmp12_local8 = tmp19_input.ij(tmp0_desc, 8, IntSerializer$getInstance(), tmp12_local8);
      tmp3_bitMask0 = tmp3_bitMask0 | 256;
      tmp13_local9 = tmp19_input.ij(tmp0_desc, 9, LongSerializer$getInstance(), tmp13_local9);
      tmp3_bitMask0 = tmp3_bitMask0 | 512;
      tmp14_local10 = tmp19_input.ij(tmp0_desc, 10, IntSerializer$getInstance(), tmp14_local10);
      tmp3_bitMask0 = tmp3_bitMask0 | 1024;
      tmp15_local11 = tmp19_input.ij(tmp0_desc, 11, StringSerializer$getInstance(), tmp15_local11);
      tmp3_bitMask0 = tmp3_bitMask0 | 2048;
      tmp16_local12 = tmp19_input.aj(tmp0_desc, 12);
      tmp3_bitMask0 = tmp3_bitMask0 | 4096;
      tmp17_local13 = tmp19_input.aj(tmp0_desc, 13);
      tmp3_bitMask0 = tmp3_bitMask0 | 8192;
      tmp18_local14 = tmp19_input.ij(tmp0_desc, 14, LongSerializer$getInstance(), tmp18_local14);
      tmp3_bitMask0 = tmp3_bitMask0 | 16384;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp19_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp19_input.ej(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          case 1:
            tmp5_local1 = tmp19_input.ej(tmp0_desc, 1);
            tmp3_bitMask0 = tmp3_bitMask0 | 2;
            break;
          case 2:
            tmp6_local2 = tmp19_input.zi(tmp0_desc, 2);
            tmp3_bitMask0 = tmp3_bitMask0 | 4;
            break;
          case 3:
            tmp7_local3 = tmp19_input.gj(tmp0_desc, 3, tmp20_cached[3].a2(), tmp7_local3);
            tmp3_bitMask0 = tmp3_bitMask0 | 8;
            break;
          case 4:
            tmp8_local4 = tmp19_input.ij(tmp0_desc, 4, LongSerializer$getInstance(), tmp8_local4);
            tmp3_bitMask0 = tmp3_bitMask0 | 16;
            break;
          case 5:
            tmp9_local5 = tmp19_input.ij(tmp0_desc, 5, LongSerializer$getInstance(), tmp9_local5);
            tmp3_bitMask0 = tmp3_bitMask0 | 32;
            break;
          case 6:
            tmp10_local6 = tmp19_input.ij(tmp0_desc, 6, IntSerializer$getInstance(), tmp10_local6);
            tmp3_bitMask0 = tmp3_bitMask0 | 64;
            break;
          case 7:
            tmp11_local7 = tmp19_input.ij(tmp0_desc, 7, IntSerializer$getInstance(), tmp11_local7);
            tmp3_bitMask0 = tmp3_bitMask0 | 128;
            break;
          case 8:
            tmp12_local8 = tmp19_input.ij(tmp0_desc, 8, IntSerializer$getInstance(), tmp12_local8);
            tmp3_bitMask0 = tmp3_bitMask0 | 256;
            break;
          case 9:
            tmp13_local9 = tmp19_input.ij(tmp0_desc, 9, LongSerializer$getInstance(), tmp13_local9);
            tmp3_bitMask0 = tmp3_bitMask0 | 512;
            break;
          case 10:
            tmp14_local10 = tmp19_input.ij(tmp0_desc, 10, IntSerializer$getInstance(), tmp14_local10);
            tmp3_bitMask0 = tmp3_bitMask0 | 1024;
            break;
          case 11:
            tmp15_local11 = tmp19_input.ij(tmp0_desc, 11, StringSerializer$getInstance(), tmp15_local11);
            tmp3_bitMask0 = tmp3_bitMask0 | 2048;
            break;
          case 12:
            tmp16_local12 = tmp19_input.aj(tmp0_desc, 12);
            tmp3_bitMask0 = tmp3_bitMask0 | 4096;
            break;
          case 13:
            tmp17_local13 = tmp19_input.aj(tmp0_desc, 13);
            tmp3_bitMask0 = tmp3_bitMask0 | 8192;
            break;
          case 14:
            tmp18_local14 = tmp19_input.ij(tmp0_desc, 14, LongSerializer$getInstance(), tmp18_local14);
            tmp3_bitMask0 = tmp3_bitMask0 | 16384;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp19_input.vi(tmp0_desc);
    return TemplateSetDto$TemplateSetDto_init_$Create$(tmp3_bitMask0, tmp4_local0, tmp5_local1, tmp6_local2, tmp7_local3, tmp8_local4, tmp9_local5, tmp10_local6, tmp11_local7, tmp12_local8, tmp13_local9, tmp14_local10, tmp15_local11, tmp16_local12, tmp17_local13, tmp18_local14, null);
  };
  protoOf(TemplateSetDto$$serializer).sf = function () {
    return this.y1f_1;
  };
  protoOf(TemplateSetDto$$serializer).sq = function () {
    var tmp0_cached = TemplateSetDto$Companion$getInstance().x1f_1;
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [StringSerializer$getInstance(), StringSerializer$getInstance(), IntSerializer$getInstance(), tmp0_cached[3].a2(), get_nullable(LongSerializer$getInstance()), get_nullable(LongSerializer$getInstance()), get_nullable(IntSerializer$getInstance()), get_nullable(IntSerializer$getInstance()), get_nullable(IntSerializer$getInstance()), get_nullable(LongSerializer$getInstance()), get_nullable(IntSerializer$getInstance()), get_nullable(StringSerializer$getInstance()), LongSerializer$getInstance(), LongSerializer$getInstance(), get_nullable(LongSerializer$getInstance())];
  };
  function TemplateSetDto$TemplateSetDto_init_$Init$(seen0, id, templateExerciseId, setIndex, role, targetWeightGrams, targetAssistanceGrams, targetRepsMin, targetRepsMax, targetRepsCurrent, dropValueGrams, targetDurationSeconds, note, createdAt, updatedAt, deletedAt, serializationConstructorMarker, $this) {
    TemplateSetDto$static_init();
    if (!(12303 === (12303 & seen0))) {
      throwMissingFieldException(seen0, 12303, TemplateSetDto$$serializer$getInstance().y1f_1);
    }
    $this.a1g_1 = id;
    $this.b1g_1 = templateExerciseId;
    $this.c1g_1 = setIndex;
    $this.d1g_1 = role;
    if (0 === (seen0 & 16))
      $this.e1g_1 = null;
    else
      $this.e1g_1 = targetWeightGrams;
    if (0 === (seen0 & 32))
      $this.f1g_1 = null;
    else
      $this.f1g_1 = targetAssistanceGrams;
    if (0 === (seen0 & 64))
      $this.g1g_1 = null;
    else
      $this.g1g_1 = targetRepsMin;
    if (0 === (seen0 & 128))
      $this.h1g_1 = null;
    else
      $this.h1g_1 = targetRepsMax;
    if (0 === (seen0 & 256))
      $this.i1g_1 = null;
    else
      $this.i1g_1 = targetRepsCurrent;
    if (0 === (seen0 & 512))
      $this.j1g_1 = null;
    else
      $this.j1g_1 = dropValueGrams;
    if (0 === (seen0 & 1024))
      $this.k1g_1 = null;
    else
      $this.k1g_1 = targetDurationSeconds;
    if (0 === (seen0 & 2048))
      $this.l1g_1 = null;
    else
      $this.l1g_1 = note;
    $this.m1g_1 = createdAt;
    $this.n1g_1 = updatedAt;
    if (0 === (seen0 & 16384))
      $this.o1g_1 = null;
    else
      $this.o1g_1 = deletedAt;
    return $this;
  }
  function TemplateSetDto$TemplateSetDto_init_$Create$(seen0, id, templateExerciseId, setIndex, role, targetWeightGrams, targetAssistanceGrams, targetRepsMin, targetRepsMax, targetRepsCurrent, dropValueGrams, targetDurationSeconds, note, createdAt, updatedAt, deletedAt, serializationConstructorMarker) {
    return TemplateSetDto$TemplateSetDto_init_$Init$(seen0, id, templateExerciseId, setIndex, role, targetWeightGrams, targetAssistanceGrams, targetRepsMin, targetRepsMax, targetRepsCurrent, dropValueGrams, targetDurationSeconds, note, createdAt, updatedAt, deletedAt, serializationConstructorMarker, objectCreate(protoOf(TemplateSetDto)));
  }
  function TemplateSetDto(id, templateExerciseId, setIndex, role, targetWeightGrams, targetAssistanceGrams, targetRepsMin, targetRepsMax, targetRepsCurrent, dropValueGrams, targetDurationSeconds, note, createdAt, updatedAt, deletedAt) {
    TemplateSetDto$Companion$getInstance();
    targetWeightGrams = targetWeightGrams === VOID ? null : targetWeightGrams;
    targetAssistanceGrams = targetAssistanceGrams === VOID ? null : targetAssistanceGrams;
    targetRepsMin = targetRepsMin === VOID ? null : targetRepsMin;
    targetRepsMax = targetRepsMax === VOID ? null : targetRepsMax;
    targetRepsCurrent = targetRepsCurrent === VOID ? null : targetRepsCurrent;
    dropValueGrams = dropValueGrams === VOID ? null : dropValueGrams;
    targetDurationSeconds = targetDurationSeconds === VOID ? null : targetDurationSeconds;
    note = note === VOID ? null : note;
    deletedAt = deletedAt === VOID ? null : deletedAt;
    TemplateSetDto$static_init();
    this.a1g_1 = id;
    this.b1g_1 = templateExerciseId;
    this.c1g_1 = setIndex;
    this.d1g_1 = role;
    this.e1g_1 = targetWeightGrams;
    this.f1g_1 = targetAssistanceGrams;
    this.g1g_1 = targetRepsMin;
    this.h1g_1 = targetRepsMax;
    this.i1g_1 = targetRepsCurrent;
    this.j1g_1 = dropValueGrams;
    this.k1g_1 = targetDurationSeconds;
    this.l1g_1 = note;
    this.m1g_1 = createdAt;
    this.n1g_1 = updatedAt;
    this.o1g_1 = deletedAt;
  }
  protoOf(TemplateSetDto).toString = function () {
    return 'TemplateSetDto(' + 'id=' + this.a1g_1 + ', ' + 'templateExerciseId=' + this.b1g_1 + ', ' + 'setIndex=' + this.c1g_1 + ', ' + 'role=' + this.d1g_1.toString() + ', ' + 'targetWeightGrams=' + toString_0(this.e1g_1) + ', ' + 'targetAssistanceGrams=' + toString_0(this.f1g_1) + ', ' + 'targetRepsMin=' + this.g1g_1 + ', ' + 'targetRepsMax=' + this.h1g_1 + ', ' + 'targetRepsCurrent=' + this.i1g_1 + ', ' + 'dropValueGrams=' + toString_0(this.j1g_1) + ', ' + 'targetDurationSeconds=' + this.k1g_1 + ', ' + 'note=' + this.l1g_1 + ', ' + 'createdAt=' + this.m1g_1.toString() + ', ' + 'updatedAt=' + this.n1g_1.toString() + ', ' + 'deletedAt=' + toString_0(this.o1g_1) + ')';
  };
  protoOf(TemplateSetDto).hashCode = function () {
    var result = getStringHashCode(this.a1g_1);
    result = imul(result, 31) + getStringHashCode(this.b1g_1) | 0;
    result = imul(result, 31) + this.c1g_1 | 0;
    result = imul(result, 31) + this.d1g_1.hashCode() | 0;
    result = imul(result, 31) + (this.e1g_1 == null ? 0 : this.e1g_1.hashCode()) | 0;
    result = imul(result, 31) + (this.f1g_1 == null ? 0 : this.f1g_1.hashCode()) | 0;
    result = imul(result, 31) + (this.g1g_1 == null ? 0 : this.g1g_1) | 0;
    result = imul(result, 31) + (this.h1g_1 == null ? 0 : this.h1g_1) | 0;
    result = imul(result, 31) + (this.i1g_1 == null ? 0 : this.i1g_1) | 0;
    result = imul(result, 31) + (this.j1g_1 == null ? 0 : this.j1g_1.hashCode()) | 0;
    result = imul(result, 31) + (this.k1g_1 == null ? 0 : this.k1g_1) | 0;
    result = imul(result, 31) + (this.l1g_1 == null ? 0 : getStringHashCode(this.l1g_1)) | 0;
    result = imul(result, 31) + this.m1g_1.hashCode() | 0;
    result = imul(result, 31) + this.n1g_1.hashCode() | 0;
    result = imul(result, 31) + (this.o1g_1 == null ? 0 : this.o1g_1.hashCode()) | 0;
    return result;
  };
  protoOf(TemplateSetDto).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof TemplateSetDto))
      return false;
    if (!(this.a1g_1 === other.a1g_1))
      return false;
    if (!(this.b1g_1 === other.b1g_1))
      return false;
    if (!(this.c1g_1 === other.c1g_1))
      return false;
    if (!this.d1g_1.equals(other.d1g_1))
      return false;
    if (!equals(this.e1g_1, other.e1g_1))
      return false;
    if (!equals(this.f1g_1, other.f1g_1))
      return false;
    if (!(this.g1g_1 == other.g1g_1))
      return false;
    if (!(this.h1g_1 == other.h1g_1))
      return false;
    if (!(this.i1g_1 == other.i1g_1))
      return false;
    if (!equals(this.j1g_1, other.j1g_1))
      return false;
    if (!(this.k1g_1 == other.k1g_1))
      return false;
    if (!(this.l1g_1 == other.l1g_1))
      return false;
    if (!equalsLong(this.m1g_1, other.m1g_1))
      return false;
    if (!equalsLong(this.n1g_1, other.n1g_1))
      return false;
    if (!equals(this.o1g_1, other.o1g_1))
      return false;
    return true;
  };
  var ExerciseDto$Companion$instance;
  function ExerciseDto$Companion$getInstance() {
    ExerciseDto$static_init();
    return ExerciseDto$Companion$instance;
  }
  function ExerciseDto$Companion$ExerciseDto$Companion$$childSerializers$_anonymous__j18eqw() {
    return new ArrayListSerializer(StringSerializer$getInstance());
  }
  var ExerciseDto$$serializer$instance;
  function ExerciseDto$$serializer$getInstance() {
    if (ExerciseDto$$serializer$instance == null)
      new ExerciseDto$$serializer();
    return ExerciseDto$$serializer$instance;
  }
  var ExerciseDto$static_init_state;
  function ExerciseDto$static_init() {
    var state = ExerciseDto$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ExerciseDto);
    }
    ExerciseDto$static_init_state = 0;
    try {
      if (ExerciseDto$Companion$instance == null)
        new ExerciseDto$Companion();
    } catch ($p) {
      var reason = $p;
      ExerciseDto$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function ExerciseDto$Companion() {
    ExerciseDto$Companion$instance = this;
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    this.p1g_1 = [null, null, null, lazy(tmp, ExerciseDto$Companion$ExerciseDto$Companion$$childSerializers$_anonymous__j18eqw), null, null, null, null, null, null, null, null, null, null, null, null, null];
  }
  function ExerciseDto$$serializer() {
    ExerciseDto$$serializer$instance = this;
    var tmp0_serialDesc = new PluginGeneratedSerialDescriptor('com.example.androidapp.shared.ExerciseDto', this, 17);
    tmp0_serialDesc.dq('id', false);
    tmp0_serialDesc.dq('name', false);
    tmp0_serialDesc.dq('primaryMuscle', false);
    tmp0_serialDesc.dq('secondaryMuscles', false);
    tmp0_serialDesc.dq('equipment', false);
    tmp0_serialDesc.dq('movementPattern', false);
    tmp0_serialDesc.dq('createdAt', false);
    tmp0_serialDesc.dq('updatedAt', false);
    tmp0_serialDesc.dq('deletedAt', true);
    tmp0_serialDesc.dq('restSeconds', true);
    tmp0_serialDesc.dq('techniqueNote', true);
    tmp0_serialDesc.dq('weightUnit', true);
    tmp0_serialDesc.dq('stepGrams', true);
    tmp0_serialDesc.dq('parentId', true);
    tmp0_serialDesc.dq('rowKind', true);
    tmp0_serialDesc.dq('isBodyweight', true);
    tmp0_serialDesc.dq('isTimed', true);
    this.q1g_1 = tmp0_serialDesc;
  }
  protoOf(ExerciseDto$$serializer).r1g = function (encoder, value) {
    var tmp0_desc = this.q1g_1;
    var tmp1_output = encoder.ui(tmp0_desc);
    var tmp2_cached = ExerciseDto$Companion$getInstance().p1g_1;
    tmp1_output.jk(tmp0_desc, 0, value.s1g_1);
    tmp1_output.jk(tmp0_desc, 1, value.t1g_1);
    tmp1_output.nk(tmp0_desc, 2, StringSerializer$getInstance(), value.u1g_1);
    tmp1_output.lk(tmp0_desc, 3, tmp2_cached[3].a2(), value.v1g_1);
    tmp1_output.nk(tmp0_desc, 4, StringSerializer$getInstance(), value.w1g_1);
    tmp1_output.nk(tmp0_desc, 5, StringSerializer$getInstance(), value.x1g_1);
    tmp1_output.fk(tmp0_desc, 6, value.y1g_1);
    tmp1_output.fk(tmp0_desc, 7, value.z1g_1);
    if (tmp1_output.rk(tmp0_desc, 8) ? true : !(value.a1h_1 == null)) {
      tmp1_output.nk(tmp0_desc, 8, LongSerializer$getInstance(), value.a1h_1);
    }
    if (tmp1_output.rk(tmp0_desc, 9) ? true : !(value.b1h_1 == null)) {
      tmp1_output.nk(tmp0_desc, 9, IntSerializer$getInstance(), value.b1h_1);
    }
    if (tmp1_output.rk(tmp0_desc, 10) ? true : !(value.c1h_1 == null)) {
      tmp1_output.nk(tmp0_desc, 10, StringSerializer$getInstance(), value.c1h_1);
    }
    if (tmp1_output.rk(tmp0_desc, 11) ? true : !(value.d1h_1 == null)) {
      tmp1_output.nk(tmp0_desc, 11, StringSerializer$getInstance(), value.d1h_1);
    }
    if (tmp1_output.rk(tmp0_desc, 12) ? true : !(value.e1h_1 == null)) {
      tmp1_output.nk(tmp0_desc, 12, LongSerializer$getInstance(), value.e1h_1);
    }
    if (tmp1_output.rk(tmp0_desc, 13) ? true : !(value.f1h_1 == null)) {
      tmp1_output.nk(tmp0_desc, 13, StringSerializer$getInstance(), value.f1h_1);
    }
    if (tmp1_output.rk(tmp0_desc, 14) ? true : !(value.g1h_1 === 'MOVEMENT')) {
      tmp1_output.jk(tmp0_desc, 14, value.g1h_1);
    }
    if (tmp1_output.rk(tmp0_desc, 15) ? true : !(value.h1h_1 === false)) {
      tmp1_output.bk(tmp0_desc, 15, value.h1h_1);
    }
    if (tmp1_output.rk(tmp0_desc, 16) ? true : !(value.i1h_1 === false)) {
      tmp1_output.bk(tmp0_desc, 16, value.i1h_1);
    }
    tmp1_output.vi(tmp0_desc);
  };
  protoOf(ExerciseDto$$serializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.r1g(encoder, tmp instanceof ExerciseDto ? tmp : THROW_CCE());
  };
  protoOf(ExerciseDto$$serializer).uf = function (decoder) {
    var tmp0_desc = this.q1g_1;
    var tmp1_flag = true;
    var tmp2_index = 0;
    var tmp3_bitMask0 = 0;
    var tmp4_local0 = null;
    var tmp5_local1 = null;
    var tmp6_local2 = null;
    var tmp7_local3 = null;
    var tmp8_local4 = null;
    var tmp9_local5 = null;
    var tmp10_local6 = new Long(0, 0);
    var tmp11_local7 = new Long(0, 0);
    var tmp12_local8 = null;
    var tmp13_local9 = null;
    var tmp14_local10 = null;
    var tmp15_local11 = null;
    var tmp16_local12 = null;
    var tmp17_local13 = null;
    var tmp18_local14 = null;
    var tmp19_local15 = false;
    var tmp20_local16 = false;
    var tmp21_input = decoder.ui(tmp0_desc);
    var tmp22_cached = ExerciseDto$Companion$getInstance().p1g_1;
    if (tmp21_input.kj()) {
      tmp4_local0 = tmp21_input.ej(tmp0_desc, 0);
      tmp3_bitMask0 = tmp3_bitMask0 | 1;
      tmp5_local1 = tmp21_input.ej(tmp0_desc, 1);
      tmp3_bitMask0 = tmp3_bitMask0 | 2;
      tmp6_local2 = tmp21_input.ij(tmp0_desc, 2, StringSerializer$getInstance(), tmp6_local2);
      tmp3_bitMask0 = tmp3_bitMask0 | 4;
      tmp7_local3 = tmp21_input.gj(tmp0_desc, 3, tmp22_cached[3].a2(), tmp7_local3);
      tmp3_bitMask0 = tmp3_bitMask0 | 8;
      tmp8_local4 = tmp21_input.ij(tmp0_desc, 4, StringSerializer$getInstance(), tmp8_local4);
      tmp3_bitMask0 = tmp3_bitMask0 | 16;
      tmp9_local5 = tmp21_input.ij(tmp0_desc, 5, StringSerializer$getInstance(), tmp9_local5);
      tmp3_bitMask0 = tmp3_bitMask0 | 32;
      tmp10_local6 = tmp21_input.aj(tmp0_desc, 6);
      tmp3_bitMask0 = tmp3_bitMask0 | 64;
      tmp11_local7 = tmp21_input.aj(tmp0_desc, 7);
      tmp3_bitMask0 = tmp3_bitMask0 | 128;
      tmp12_local8 = tmp21_input.ij(tmp0_desc, 8, LongSerializer$getInstance(), tmp12_local8);
      tmp3_bitMask0 = tmp3_bitMask0 | 256;
      tmp13_local9 = tmp21_input.ij(tmp0_desc, 9, IntSerializer$getInstance(), tmp13_local9);
      tmp3_bitMask0 = tmp3_bitMask0 | 512;
      tmp14_local10 = tmp21_input.ij(tmp0_desc, 10, StringSerializer$getInstance(), tmp14_local10);
      tmp3_bitMask0 = tmp3_bitMask0 | 1024;
      tmp15_local11 = tmp21_input.ij(tmp0_desc, 11, StringSerializer$getInstance(), tmp15_local11);
      tmp3_bitMask0 = tmp3_bitMask0 | 2048;
      tmp16_local12 = tmp21_input.ij(tmp0_desc, 12, LongSerializer$getInstance(), tmp16_local12);
      tmp3_bitMask0 = tmp3_bitMask0 | 4096;
      tmp17_local13 = tmp21_input.ij(tmp0_desc, 13, StringSerializer$getInstance(), tmp17_local13);
      tmp3_bitMask0 = tmp3_bitMask0 | 8192;
      tmp18_local14 = tmp21_input.ej(tmp0_desc, 14);
      tmp3_bitMask0 = tmp3_bitMask0 | 16384;
      tmp19_local15 = tmp21_input.wi(tmp0_desc, 15);
      tmp3_bitMask0 = tmp3_bitMask0 | 32768;
      tmp20_local16 = tmp21_input.wi(tmp0_desc, 16);
      tmp3_bitMask0 = tmp3_bitMask0 | 65536;
    } else
      while (tmp1_flag) {
        tmp2_index = tmp21_input.lj(tmp0_desc);
        switch (tmp2_index) {
          case -1:
            tmp1_flag = false;
            break;
          case 0:
            tmp4_local0 = tmp21_input.ej(tmp0_desc, 0);
            tmp3_bitMask0 = tmp3_bitMask0 | 1;
            break;
          case 1:
            tmp5_local1 = tmp21_input.ej(tmp0_desc, 1);
            tmp3_bitMask0 = tmp3_bitMask0 | 2;
            break;
          case 2:
            tmp6_local2 = tmp21_input.ij(tmp0_desc, 2, StringSerializer$getInstance(), tmp6_local2);
            tmp3_bitMask0 = tmp3_bitMask0 | 4;
            break;
          case 3:
            tmp7_local3 = tmp21_input.gj(tmp0_desc, 3, tmp22_cached[3].a2(), tmp7_local3);
            tmp3_bitMask0 = tmp3_bitMask0 | 8;
            break;
          case 4:
            tmp8_local4 = tmp21_input.ij(tmp0_desc, 4, StringSerializer$getInstance(), tmp8_local4);
            tmp3_bitMask0 = tmp3_bitMask0 | 16;
            break;
          case 5:
            tmp9_local5 = tmp21_input.ij(tmp0_desc, 5, StringSerializer$getInstance(), tmp9_local5);
            tmp3_bitMask0 = tmp3_bitMask0 | 32;
            break;
          case 6:
            tmp10_local6 = tmp21_input.aj(tmp0_desc, 6);
            tmp3_bitMask0 = tmp3_bitMask0 | 64;
            break;
          case 7:
            tmp11_local7 = tmp21_input.aj(tmp0_desc, 7);
            tmp3_bitMask0 = tmp3_bitMask0 | 128;
            break;
          case 8:
            tmp12_local8 = tmp21_input.ij(tmp0_desc, 8, LongSerializer$getInstance(), tmp12_local8);
            tmp3_bitMask0 = tmp3_bitMask0 | 256;
            break;
          case 9:
            tmp13_local9 = tmp21_input.ij(tmp0_desc, 9, IntSerializer$getInstance(), tmp13_local9);
            tmp3_bitMask0 = tmp3_bitMask0 | 512;
            break;
          case 10:
            tmp14_local10 = tmp21_input.ij(tmp0_desc, 10, StringSerializer$getInstance(), tmp14_local10);
            tmp3_bitMask0 = tmp3_bitMask0 | 1024;
            break;
          case 11:
            tmp15_local11 = tmp21_input.ij(tmp0_desc, 11, StringSerializer$getInstance(), tmp15_local11);
            tmp3_bitMask0 = tmp3_bitMask0 | 2048;
            break;
          case 12:
            tmp16_local12 = tmp21_input.ij(tmp0_desc, 12, LongSerializer$getInstance(), tmp16_local12);
            tmp3_bitMask0 = tmp3_bitMask0 | 4096;
            break;
          case 13:
            tmp17_local13 = tmp21_input.ij(tmp0_desc, 13, StringSerializer$getInstance(), tmp17_local13);
            tmp3_bitMask0 = tmp3_bitMask0 | 8192;
            break;
          case 14:
            tmp18_local14 = tmp21_input.ej(tmp0_desc, 14);
            tmp3_bitMask0 = tmp3_bitMask0 | 16384;
            break;
          case 15:
            tmp19_local15 = tmp21_input.wi(tmp0_desc, 15);
            tmp3_bitMask0 = tmp3_bitMask0 | 32768;
            break;
          case 16:
            tmp20_local16 = tmp21_input.wi(tmp0_desc, 16);
            tmp3_bitMask0 = tmp3_bitMask0 | 65536;
            break;
          default:
            throw UnknownFieldException$UnknownFieldException_init_$Create$(tmp2_index);
        }
      }
    tmp21_input.vi(tmp0_desc);
    return ExerciseDto$ExerciseDto_init_$Create$(tmp3_bitMask0, tmp4_local0, tmp5_local1, tmp6_local2, tmp7_local3, tmp8_local4, tmp9_local5, tmp10_local6, tmp11_local7, tmp12_local8, tmp13_local9, tmp14_local10, tmp15_local11, tmp16_local12, tmp17_local13, tmp18_local14, tmp19_local15, tmp20_local16, null);
  };
  protoOf(ExerciseDto$$serializer).sf = function () {
    return this.q1g_1;
  };
  protoOf(ExerciseDto$$serializer).sq = function () {
    var tmp0_cached = ExerciseDto$Companion$getInstance().p1g_1;
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [StringSerializer$getInstance(), StringSerializer$getInstance(), get_nullable(StringSerializer$getInstance()), tmp0_cached[3].a2(), get_nullable(StringSerializer$getInstance()), get_nullable(StringSerializer$getInstance()), LongSerializer$getInstance(), LongSerializer$getInstance(), get_nullable(LongSerializer$getInstance()), get_nullable(IntSerializer$getInstance()), get_nullable(StringSerializer$getInstance()), get_nullable(StringSerializer$getInstance()), get_nullable(LongSerializer$getInstance()), get_nullable(StringSerializer$getInstance()), StringSerializer$getInstance(), BooleanSerializer$getInstance(), BooleanSerializer$getInstance()];
  };
  function ExerciseDto$ExerciseDto_init_$Init$(seen0, id, name, primaryMuscle, secondaryMuscles, equipment, movementPattern, createdAt, updatedAt, deletedAt, restSeconds, techniqueNote, weightUnit, stepGrams, parentId, rowKind, isBodyweight, isTimed, serializationConstructorMarker, $this) {
    ExerciseDto$static_init();
    if (!(255 === (255 & seen0))) {
      throwMissingFieldException(seen0, 255, ExerciseDto$$serializer$getInstance().q1g_1);
    }
    $this.s1g_1 = id;
    $this.t1g_1 = name;
    $this.u1g_1 = primaryMuscle;
    $this.v1g_1 = secondaryMuscles;
    $this.w1g_1 = equipment;
    $this.x1g_1 = movementPattern;
    $this.y1g_1 = createdAt;
    $this.z1g_1 = updatedAt;
    if (0 === (seen0 & 256))
      $this.a1h_1 = null;
    else
      $this.a1h_1 = deletedAt;
    if (0 === (seen0 & 512))
      $this.b1h_1 = null;
    else
      $this.b1h_1 = restSeconds;
    if (0 === (seen0 & 1024))
      $this.c1h_1 = null;
    else
      $this.c1h_1 = techniqueNote;
    if (0 === (seen0 & 2048))
      $this.d1h_1 = null;
    else
      $this.d1h_1 = weightUnit;
    if (0 === (seen0 & 4096))
      $this.e1h_1 = null;
    else
      $this.e1h_1 = stepGrams;
    if (0 === (seen0 & 8192))
      $this.f1h_1 = null;
    else
      $this.f1h_1 = parentId;
    if (0 === (seen0 & 16384))
      $this.g1h_1 = 'MOVEMENT';
    else
      $this.g1h_1 = rowKind;
    if (0 === (seen0 & 32768))
      $this.h1h_1 = false;
    else
      $this.h1h_1 = isBodyweight;
    if (0 === (seen0 & 65536))
      $this.i1h_1 = false;
    else
      $this.i1h_1 = isTimed;
    return $this;
  }
  function ExerciseDto$ExerciseDto_init_$Create$(seen0, id, name, primaryMuscle, secondaryMuscles, equipment, movementPattern, createdAt, updatedAt, deletedAt, restSeconds, techniqueNote, weightUnit, stepGrams, parentId, rowKind, isBodyweight, isTimed, serializationConstructorMarker) {
    return ExerciseDto$ExerciseDto_init_$Init$(seen0, id, name, primaryMuscle, secondaryMuscles, equipment, movementPattern, createdAt, updatedAt, deletedAt, restSeconds, techniqueNote, weightUnit, stepGrams, parentId, rowKind, isBodyweight, isTimed, serializationConstructorMarker, objectCreate(protoOf(ExerciseDto)));
  }
  function ExerciseDto(id, name, primaryMuscle, secondaryMuscles, equipment, movementPattern, createdAt, updatedAt, deletedAt, restSeconds, techniqueNote, weightUnit, stepGrams, parentId, rowKind, isBodyweight, isTimed) {
    ExerciseDto$Companion$getInstance();
    deletedAt = deletedAt === VOID ? null : deletedAt;
    restSeconds = restSeconds === VOID ? null : restSeconds;
    techniqueNote = techniqueNote === VOID ? null : techniqueNote;
    weightUnit = weightUnit === VOID ? null : weightUnit;
    stepGrams = stepGrams === VOID ? null : stepGrams;
    parentId = parentId === VOID ? null : parentId;
    rowKind = rowKind === VOID ? 'MOVEMENT' : rowKind;
    isBodyweight = isBodyweight === VOID ? false : isBodyweight;
    isTimed = isTimed === VOID ? false : isTimed;
    ExerciseDto$static_init();
    this.s1g_1 = id;
    this.t1g_1 = name;
    this.u1g_1 = primaryMuscle;
    this.v1g_1 = secondaryMuscles;
    this.w1g_1 = equipment;
    this.x1g_1 = movementPattern;
    this.y1g_1 = createdAt;
    this.z1g_1 = updatedAt;
    this.a1h_1 = deletedAt;
    this.b1h_1 = restSeconds;
    this.c1h_1 = techniqueNote;
    this.d1h_1 = weightUnit;
    this.e1h_1 = stepGrams;
    this.f1h_1 = parentId;
    this.g1h_1 = rowKind;
    this.h1h_1 = isBodyweight;
    this.i1h_1 = isTimed;
  }
  protoOf(ExerciseDto).toString = function () {
    return 'ExerciseDto(' + 'id=' + this.s1g_1 + ', ' + 'name=' + this.t1g_1 + ', ' + 'primaryMuscle=' + this.u1g_1 + ', ' + 'secondaryMuscles=' + toString(this.v1g_1) + ', ' + 'equipment=' + this.w1g_1 + ', ' + 'movementPattern=' + this.x1g_1 + ', ' + 'createdAt=' + this.y1g_1.toString() + ', ' + 'updatedAt=' + this.z1g_1.toString() + ', ' + 'deletedAt=' + toString_0(this.a1h_1) + ', ' + 'restSeconds=' + this.b1h_1 + ', ' + 'techniqueNote=' + this.c1h_1 + ', ' + 'weightUnit=' + this.d1h_1 + ', ' + 'stepGrams=' + toString_0(this.e1h_1) + ', ' + 'parentId=' + this.f1h_1 + ', ' + 'rowKind=' + this.g1h_1 + ', ' + 'isBodyweight=' + this.h1h_1 + ', ' + 'isTimed=' + this.i1h_1 + ')';
  };
  protoOf(ExerciseDto).hashCode = function () {
    var result = getStringHashCode(this.s1g_1);
    result = imul(result, 31) + getStringHashCode(this.t1g_1) | 0;
    result = imul(result, 31) + (this.u1g_1 == null ? 0 : getStringHashCode(this.u1g_1)) | 0;
    result = imul(result, 31) + hashCode(this.v1g_1) | 0;
    result = imul(result, 31) + (this.w1g_1 == null ? 0 : getStringHashCode(this.w1g_1)) | 0;
    result = imul(result, 31) + (this.x1g_1 == null ? 0 : getStringHashCode(this.x1g_1)) | 0;
    result = imul(result, 31) + this.y1g_1.hashCode() | 0;
    result = imul(result, 31) + this.z1g_1.hashCode() | 0;
    result = imul(result, 31) + (this.a1h_1 == null ? 0 : this.a1h_1.hashCode()) | 0;
    result = imul(result, 31) + (this.b1h_1 == null ? 0 : this.b1h_1) | 0;
    result = imul(result, 31) + (this.c1h_1 == null ? 0 : getStringHashCode(this.c1h_1)) | 0;
    result = imul(result, 31) + (this.d1h_1 == null ? 0 : getStringHashCode(this.d1h_1)) | 0;
    result = imul(result, 31) + (this.e1h_1 == null ? 0 : this.e1h_1.hashCode()) | 0;
    result = imul(result, 31) + (this.f1h_1 == null ? 0 : getStringHashCode(this.f1h_1)) | 0;
    result = imul(result, 31) + getStringHashCode(this.g1h_1) | 0;
    result = imul(result, 31) + getBooleanHashCode(this.h1h_1) | 0;
    result = imul(result, 31) + getBooleanHashCode(this.i1h_1) | 0;
    return result;
  };
  protoOf(ExerciseDto).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof ExerciseDto))
      return false;
    if (!(this.s1g_1 === other.s1g_1))
      return false;
    if (!(this.t1g_1 === other.t1g_1))
      return false;
    if (!(this.u1g_1 == other.u1g_1))
      return false;
    if (!equals(this.v1g_1, other.v1g_1))
      return false;
    if (!(this.w1g_1 == other.w1g_1))
      return false;
    if (!(this.x1g_1 == other.x1g_1))
      return false;
    if (!equalsLong(this.y1g_1, other.y1g_1))
      return false;
    if (!equalsLong(this.z1g_1, other.z1g_1))
      return false;
    if (!equals(this.a1h_1, other.a1h_1))
      return false;
    if (!(this.b1h_1 == other.b1h_1))
      return false;
    if (!(this.c1h_1 == other.c1h_1))
      return false;
    if (!(this.d1h_1 == other.d1h_1))
      return false;
    if (!equals(this.e1h_1, other.e1h_1))
      return false;
    if (!(this.f1h_1 == other.f1h_1))
      return false;
    if (!(this.g1h_1 === other.g1h_1))
      return false;
    if (!(this.h1h_1 === other.h1h_1))
      return false;
    if (!(this.i1h_1 === other.i1h_1))
      return false;
    return true;
  };
  var Weekday$Companion$instance;
  function Weekday$Companion$getInstance() {
    Weekday$static_init();
    return Weekday$Companion$instance;
  }
  function Weekday$Companion$_get_$cachedSerializer__y2cqd7($this) {
    return $this.o1e_1.a2();
  }
  function Weekday$Companion$Weekday$Companion$_anonymous__88lmv9() {
    return createSimpleEnumSerializer('com.example.androidapp.shared.Weekday', Weekday$values());
  }
  var Weekday$static_init_state;
  function Weekday$static_init() {
    var state = Weekday$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(Weekday);
    }
    Weekday$static_init_state = 0;
    try {
      Weekday$MONDAY$instance = new Weekday('MONDAY', 0);
      Weekday$TUESDAY$instance = new Weekday('TUESDAY', 1);
      Weekday$WEDNESDAY$instance = new Weekday('WEDNESDAY', 2);
      Weekday$THURSDAY$instance = new Weekday('THURSDAY', 3);
      Weekday$FRIDAY$instance = new Weekday('FRIDAY', 4);
      Weekday$SATURDAY$instance = new Weekday('SATURDAY', 5);
      Weekday$SUNDAY$instance = new Weekday('SUNDAY', 6);
      if (Weekday$Companion$instance == null)
        new Weekday$Companion();
    } catch ($p) {
      var reason = $p;
      Weekday$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  var Weekday$MONDAY$instance;
  var Weekday$TUESDAY$instance;
  var Weekday$WEDNESDAY$instance;
  var Weekday$THURSDAY$instance;
  var Weekday$FRIDAY$instance;
  var Weekday$SATURDAY$instance;
  var Weekday$SUNDAY$instance;
  function Weekday$values() {
    Weekday$static_init();
    return [Weekday$MONDAY$getInstance(), Weekday$TUESDAY$getInstance(), Weekday$WEDNESDAY$getInstance(), Weekday$THURSDAY$getInstance(), Weekday$FRIDAY$getInstance(), Weekday$SATURDAY$getInstance(), Weekday$SUNDAY$getInstance()];
  }
  function Weekday$Companion() {
    Weekday$Companion$instance = this;
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    this.o1e_1 = lazy(tmp, Weekday$Companion$Weekday$Companion$_anonymous__88lmv9);
  }
  protoOf(Weekday$Companion).g12 = function () {
    return Weekday$Companion$_get_$cachedSerializer__y2cqd7(this);
  };
  protoOf(Weekday$Companion).fr = function (typeParamsSerializers) {
    return this.g12();
  };
  function Weekday$MONDAY$getInstance() {
    Weekday$static_init();
    return Weekday$MONDAY$instance;
  }
  function Weekday$TUESDAY$getInstance() {
    Weekday$static_init();
    return Weekday$TUESDAY$instance;
  }
  function Weekday$WEDNESDAY$getInstance() {
    Weekday$static_init();
    return Weekday$WEDNESDAY$instance;
  }
  function Weekday$THURSDAY$getInstance() {
    Weekday$static_init();
    return Weekday$THURSDAY$instance;
  }
  function Weekday$FRIDAY$getInstance() {
    Weekday$static_init();
    return Weekday$FRIDAY$instance;
  }
  function Weekday$SATURDAY$getInstance() {
    Weekday$static_init();
    return Weekday$SATURDAY$instance;
  }
  function Weekday$SUNDAY$getInstance() {
    Weekday$static_init();
    return Weekday$SUNDAY$instance;
  }
  function Weekday(name, ordinal) {
    Enum.call(this, name, ordinal);
  }
  var ProgramSetRole$Companion$instance;
  function ProgramSetRole$Companion$getInstance() {
    ProgramSetRole$static_init();
    return ProgramSetRole$Companion$instance;
  }
  function ProgramSetRole$Companion$_get_$cachedSerializer__fueesx($this) {
    return $this.w1f_1.a2();
  }
  function ProgramSetRole$Companion$ProgramSetRole$Companion$_anonymous__trkuhf() {
    return createSimpleEnumSerializer('com.example.androidapp.shared.ProgramSetRole', ProgramSetRole$values());
  }
  var ProgramSetRole$static_init_state;
  function ProgramSetRole$static_init() {
    var state = ProgramSetRole$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ProgramSetRole);
    }
    ProgramSetRole$static_init_state = 0;
    try {
      ProgramSetRole$NORMAL$instance = new ProgramSetRole('NORMAL', 0);
      ProgramSetRole$WARMUP$instance = new ProgramSetRole('WARMUP', 1);
      ProgramSetRole$TOP_SET$instance = new ProgramSetRole('TOP_SET', 2);
      ProgramSetRole$DROP$instance = new ProgramSetRole('DROP', 3);
      ProgramSetRole$CLUSTER$instance = new ProgramSetRole('CLUSTER', 4);
      ProgramSetRole$PARTIAL$instance = new ProgramSetRole('PARTIAL', 5);
      ProgramSetRole$FAILURE$instance = new ProgramSetRole('FAILURE', 6);
      if (ProgramSetRole$Companion$instance == null)
        new ProgramSetRole$Companion();
    } catch ($p) {
      var reason = $p;
      ProgramSetRole$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  var ProgramSetRole$NORMAL$instance;
  var ProgramSetRole$WARMUP$instance;
  var ProgramSetRole$TOP_SET$instance;
  var ProgramSetRole$DROP$instance;
  var ProgramSetRole$CLUSTER$instance;
  var ProgramSetRole$PARTIAL$instance;
  var ProgramSetRole$FAILURE$instance;
  function ProgramSetRole$values() {
    ProgramSetRole$static_init();
    return [ProgramSetRole$NORMAL$getInstance(), ProgramSetRole$WARMUP$getInstance(), ProgramSetRole$TOP_SET$getInstance(), ProgramSetRole$DROP$getInstance(), ProgramSetRole$CLUSTER$getInstance(), ProgramSetRole$PARTIAL$getInstance(), ProgramSetRole$FAILURE$getInstance()];
  }
  function ProgramSetRole$Companion() {
    ProgramSetRole$Companion$instance = this;
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    this.w1f_1 = lazy(tmp, ProgramSetRole$Companion$ProgramSetRole$Companion$_anonymous__trkuhf);
  }
  protoOf(ProgramSetRole$Companion).g12 = function () {
    return ProgramSetRole$Companion$_get_$cachedSerializer__fueesx(this);
  };
  protoOf(ProgramSetRole$Companion).fr = function (typeParamsSerializers) {
    return this.g12();
  };
  function ProgramSetRole$NORMAL$getInstance() {
    ProgramSetRole$static_init();
    return ProgramSetRole$NORMAL$instance;
  }
  function ProgramSetRole$WARMUP$getInstance() {
    ProgramSetRole$static_init();
    return ProgramSetRole$WARMUP$instance;
  }
  function ProgramSetRole$TOP_SET$getInstance() {
    ProgramSetRole$static_init();
    return ProgramSetRole$TOP_SET$instance;
  }
  function ProgramSetRole$DROP$getInstance() {
    ProgramSetRole$static_init();
    return ProgramSetRole$DROP$instance;
  }
  function ProgramSetRole$CLUSTER$getInstance() {
    ProgramSetRole$static_init();
    return ProgramSetRole$CLUSTER$instance;
  }
  function ProgramSetRole$PARTIAL$getInstance() {
    ProgramSetRole$static_init();
    return ProgramSetRole$PARTIAL$instance;
  }
  function ProgramSetRole$FAILURE$getInstance() {
    ProgramSetRole$static_init();
    return ProgramSetRole$FAILURE$instance;
  }
  function ProgramSetRole(name, ordinal) {
    Enum.call(this, name, ordinal);
  }
  protoOf(ProgramSetRole).l1h = function () {
    return this.equals(ProgramSetRole$DROP$getInstance()) || this.equals(ProgramSetRole$CLUSTER$getInstance()) || this.equals(ProgramSetRole$PARTIAL$getInstance());
  };
  var ChangeKind$static_init_state;
  function ChangeKind$static_init() {
    var state = ChangeKind$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ChangeKind);
    }
    ChangeKind$static_init_state = 0;
    try {
      ChangeKind$PROGRAM_RENAMED$instance = new ChangeKind('PROGRAM_RENAMED', 0);
      ChangeKind$PROGRAM_KIND$instance = new ChangeKind('PROGRAM_KIND', 1);
      ChangeKind$PROGRAM_START$instance = new ChangeKind('PROGRAM_START', 2);
      ChangeKind$SLOT_ADDED$instance = new ChangeKind('SLOT_ADDED', 3);
      ChangeKind$SLOT_UPDATED$instance = new ChangeKind('SLOT_UPDATED', 4);
      ChangeKind$SLOT_REMOVED$instance = new ChangeKind('SLOT_REMOVED', 5);
      ChangeKind$TEMPLATE_ADDED$instance = new ChangeKind('TEMPLATE_ADDED', 6);
      ChangeKind$TEMPLATE_UPDATED$instance = new ChangeKind('TEMPLATE_UPDATED', 7);
      ChangeKind$TEMPLATE_EXERCISE_ADDED$instance = new ChangeKind('TEMPLATE_EXERCISE_ADDED', 8);
      ChangeKind$TEMPLATE_EXERCISE_UPDATED$instance = new ChangeKind('TEMPLATE_EXERCISE_UPDATED', 9);
      ChangeKind$TEMPLATE_EXERCISE_REMOVED$instance = new ChangeKind('TEMPLATE_EXERCISE_REMOVED', 10);
      ChangeKind$SET_ADDED$instance = new ChangeKind('SET_ADDED', 11);
      ChangeKind$SET_UPDATED$instance = new ChangeKind('SET_UPDATED', 12);
      ChangeKind$SET_REMOVED$instance = new ChangeKind('SET_REMOVED', 13);
      ChangeKind$EXERCISE_ADDED$instance = new ChangeKind('EXERCISE_ADDED', 14);
    } catch ($p) {
      var reason = $p;
      ChangeKind$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  var ChangeKind$PROGRAM_RENAMED$instance;
  var ChangeKind$PROGRAM_KIND$instance;
  var ChangeKind$PROGRAM_START$instance;
  var ChangeKind$SLOT_ADDED$instance;
  var ChangeKind$SLOT_UPDATED$instance;
  var ChangeKind$SLOT_REMOVED$instance;
  var ChangeKind$TEMPLATE_ADDED$instance;
  var ChangeKind$TEMPLATE_UPDATED$instance;
  var ChangeKind$TEMPLATE_EXERCISE_ADDED$instance;
  var ChangeKind$TEMPLATE_EXERCISE_UPDATED$instance;
  var ChangeKind$TEMPLATE_EXERCISE_REMOVED$instance;
  var ChangeKind$SET_ADDED$instance;
  var ChangeKind$SET_UPDATED$instance;
  var ChangeKind$SET_REMOVED$instance;
  var ChangeKind$EXERCISE_ADDED$instance;
  function ChangeKind$PROGRAM_RENAMED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$PROGRAM_RENAMED$instance;
  }
  function ChangeKind$PROGRAM_KIND$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$PROGRAM_KIND$instance;
  }
  function ChangeKind$PROGRAM_START$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$PROGRAM_START$instance;
  }
  function ChangeKind$SLOT_ADDED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$SLOT_ADDED$instance;
  }
  function ChangeKind$SLOT_UPDATED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$SLOT_UPDATED$instance;
  }
  function ChangeKind$SLOT_REMOVED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$SLOT_REMOVED$instance;
  }
  function ChangeKind$TEMPLATE_ADDED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$TEMPLATE_ADDED$instance;
  }
  function ChangeKind$TEMPLATE_UPDATED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$TEMPLATE_UPDATED$instance;
  }
  function ChangeKind$TEMPLATE_EXERCISE_ADDED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$TEMPLATE_EXERCISE_ADDED$instance;
  }
  function ChangeKind$TEMPLATE_EXERCISE_UPDATED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$TEMPLATE_EXERCISE_UPDATED$instance;
  }
  function ChangeKind$TEMPLATE_EXERCISE_REMOVED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$TEMPLATE_EXERCISE_REMOVED$instance;
  }
  function ChangeKind$SET_ADDED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$SET_ADDED$instance;
  }
  function ChangeKind$SET_UPDATED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$SET_UPDATED$instance;
  }
  function ChangeKind$SET_REMOVED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$SET_REMOVED$instance;
  }
  function ChangeKind$EXERCISE_ADDED$getInstance() {
    ChangeKind$static_init();
    return ChangeKind$EXERCISE_ADDED$instance;
  }
  function ChangeKind(name, ordinal) {
    Enum.call(this, name, ordinal);
  }
  function Change(kind, id, name, detail) {
    name = name === VOID ? null : name;
    detail = detail === VOID ? null : detail;
    this.d1c_1 = kind;
    this.e1c_1 = id;
    this.f1c_1 = name;
    this.g1c_1 = detail;
  }
  protoOf(Change).toString = function () {
    return 'Change(' + 'kind=' + this.d1c_1.toString() + ', ' + 'id=' + this.e1c_1 + ', ' + 'name=' + this.f1c_1 + ', ' + 'detail=' + this.g1c_1 + ')';
  };
  protoOf(Change).hashCode = function () {
    var result = this.d1c_1.hashCode();
    result = imul(result, 31) + getStringHashCode(this.e1c_1) | 0;
    result = imul(result, 31) + (this.f1c_1 == null ? 0 : getStringHashCode(this.f1c_1)) | 0;
    result = imul(result, 31) + (this.g1c_1 == null ? 0 : getStringHashCode(this.g1c_1)) | 0;
    return result;
  };
  protoOf(Change).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof Change))
      return false;
    if (!this.d1c_1.equals(other.d1c_1))
      return false;
    if (!(this.e1c_1 === other.e1c_1))
      return false;
    if (!(this.f1c_1 == other.f1c_1))
      return false;
    if (!(this.g1c_1 == other.g1c_1))
      return false;
    return true;
  };
  var WarningCode$static_init_state;
  function WarningCode$static_init() {
    var state = WarningCode$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(WarningCode);
    }
    WarningCode$static_init_state = 0;
    try {
      WarningCode$NEW_MOVEMENT$instance = new WarningCode('NEW_MOVEMENT', 0);
      WarningCode$WORKOUT_KEPT$instance = new WarningCode('WORKOUT_KEPT', 1);
    } catch ($p) {
      var reason = $p;
      WarningCode$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  var WarningCode$NEW_MOVEMENT$instance;
  var WarningCode$WORKOUT_KEPT$instance;
  function WarningCode$NEW_MOVEMENT$getInstance() {
    WarningCode$static_init();
    return WarningCode$NEW_MOVEMENT$instance;
  }
  function WarningCode$WORKOUT_KEPT$getInstance() {
    WarningCode$static_init();
    return WarningCode$WORKOUT_KEPT$instance;
  }
  function WarningCode(name, ordinal) {
    Enum.call(this, name, ordinal);
  }
  function PlanWarning(code, id, name) {
    id = id === VOID ? null : id;
    name = name === VOID ? null : name;
    this.h1c_1 = code;
    this.i1c_1 = id;
    this.j1c_1 = name;
  }
  protoOf(PlanWarning).toString = function () {
    return 'PlanWarning(' + 'code=' + this.h1c_1.toString() + ', ' + 'id=' + this.i1c_1 + ', ' + 'name=' + this.j1c_1 + ')';
  };
  protoOf(PlanWarning).hashCode = function () {
    var result = this.h1c_1.hashCode();
    result = imul(result, 31) + (this.i1c_1 == null ? 0 : getStringHashCode(this.i1c_1)) | 0;
    result = imul(result, 31) + (this.j1c_1 == null ? 0 : getStringHashCode(this.j1c_1)) | 0;
    return result;
  };
  protoOf(PlanWarning).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof PlanWarning))
      return false;
    if (!this.h1c_1.equals(other.h1c_1))
      return false;
    if (!(this.i1c_1 == other.i1c_1))
      return false;
    if (!(this.j1c_1 == other.j1c_1))
      return false;
    return true;
  };
  function PlanResult$Ready(changes, warnings) {
    this.b1c_1 = changes;
    this.c1c_1 = warnings;
  }
  protoOf(PlanResult$Ready).toString = function () {
    return 'Ready(' + 'changes=' + toString(this.b1c_1) + ', ' + 'warnings=' + toString(this.c1c_1) + ')';
  };
  protoOf(PlanResult$Ready).hashCode = function () {
    var result = hashCode(this.b1c_1);
    result = imul(result, 31) + hashCode(this.c1c_1) | 0;
    return result;
  };
  protoOf(PlanResult$Ready).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof PlanResult$Ready))
      return false;
    if (!equals(this.b1c_1, other.b1c_1))
      return false;
    if (!equals(this.c1c_1, other.c1c_1))
      return false;
    return true;
  };
  function PlanResult$Refused(problems) {
    this.k1c_1 = problems;
  }
  protoOf(PlanResult$Refused).toString = function () {
    return 'Refused(' + 'problems=' + toString(this.k1c_1) + ')';
  };
  protoOf(PlanResult$Refused).hashCode = function () {
    return hashCode(this.k1c_1);
  };
  protoOf(PlanResult$Refused).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof PlanResult$Refused))
      return false;
    if (!equals(this.k1c_1, other.k1c_1))
      return false;
    return true;
  };
  function plan(snapshot, edit, deviceNewestWrite) {
    deviceNewestWrite = deviceNewestWrite === VOID ? null : deviceNewestWrite;
    var tmp0_safe_receiver = refusalProblems(snapshot, edit, deviceNewestWrite);
    if (tmp0_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      return new PlanResult$Refused(tmp0_safe_receiver);
    }
    // Inline function 'kotlin.collections.mutableListOf' call
    var warnings = ArrayList$ArrayList_init_$Create$_0();
    // Inline function 'kotlin.collections.buildList' call
    // Inline function 'kotlin.collections.buildListInternal' call
    // Inline function 'kotlin.apply' call
    var this_0 = ArrayList$ArrayList_init_$Create$_0();
    this_0.e1(planProgram(snapshot, edit));
    this_0.e1(planSlots(snapshot, edit, warnings));
    this_0.e1(planTemplates(snapshot, edit));
    this_0.e1(planTemplateExercises(snapshot, edit));
    this_0.e1(planSets(snapshot, edit));
    this_0.e1(planExercises(snapshot, edit, warnings));
    var changes = this_0.l4();
    return new PlanResult$Ready(changes, warnings);
  }
  function refusalProblems(snapshot, edit, deviceNewestWrite) {
    var marker = edit.x1d_1;
    var shape = marker == null ? new ProgramProblem(ProblemCode$NO_EDIT_MARKER$getInstance(), 'edit') : !(edit.r1d_1.f1e_1 === snapshot.r1d_1.f1e_1) ? new ProgramProblem(ProblemCode$PROGRAM_MISMATCH$getInstance(), 'program.id', edit.r1d_1.f1e_1) : !(snapshot.r1d_1.n1e_1 == null) ? new ProgramProblem(ProblemCode$PROGRAM_MISSING$getInstance(), 'program.id', edit.r1d_1.f1e_1) : !(edit.r1d_1.n1e_1 == null) ? new ProgramProblem(ProblemCode$MALFORMED$getInstance(), 'program.deletedAt') : null;
    var invalid = validate(edit);
    var tmp;
    if (marker == null) {
      tmp = null;
    } else {
      // Inline function 'kotlin.let' call
      tmp = staleProblem(snapshot, marker, deviceNewestWrite);
    }
    var stale = tmp;
    var tmp_0;
    if (shape == null) {
      tmp_0 = null;
    } else {
      // Inline function 'kotlin.let' call
      tmp_0 = listOf(shape);
    }
    var tmp2_elvis_lhs = tmp_0;
    var tmp_1;
    if (tmp2_elvis_lhs == null) {
      // Inline function 'kotlin.takeIf' call
      var tmp_2;
      // Inline function 'kotlin.collections.isNotEmpty' call
      if (!invalid.r()) {
        tmp_2 = invalid;
      } else {
        tmp_2 = null;
      }
      tmp_1 = tmp_2;
    } else {
      tmp_1 = tmp2_elvis_lhs;
    }
    var tmp3_elvis_lhs = tmp_1;
    var tmp_3;
    if (tmp3_elvis_lhs == null) {
      var tmp_4;
      if (stale == null) {
        tmp_4 = null;
      } else {
        // Inline function 'kotlin.let' call
        tmp_4 = listOf(stale);
      }
      tmp_3 = tmp_4;
    } else {
      tmp_3 = tmp3_elvis_lhs;
    }
    return tmp_3;
  }
  function staleProblem(snapshot, marker, deviceNewestWrite) {
    var fromDocument = latestWrite(snapshot);
    var tmp;
    if (deviceNewestWrite == null) {
      tmp = fromDocument;
    } else {
      // Inline function 'kotlin.comparisons.maxOf' call
      tmp = compare(fromDocument, deviceNewestWrite) >= 0 ? fromDocument : deviceNewestWrite;
    }
    var newestWrite = tmp;
    var tmp_0;
    if (compare(newestWrite, marker.a1e_1) > 0) {
      tmp_0 = new ProgramProblem(ProblemCode$STALE_BASE$getInstance(), 'edit.baseExportedAt', newestWrite.toString());
    } else {
      tmp_0 = null;
    }
    return tmp_0;
  }
  function planProgram(snapshot, edit) {
    // Inline function 'kotlin.collections.mutableListOf' call
    var changes = ArrayList$ArrayList_init_$Create$_0();
    if (!(snapshot.r1d_1.g1e_1 === edit.r1d_1.g1e_1)) {
      // Inline function 'kotlin.collections.plusAssign' call
      var element = new Change(ChangeKind$PROGRAM_RENAMED$getInstance(), edit.r1d_1.f1e_1, edit.r1d_1.g1e_1);
      changes.y(element);
    }
    if (!snapshot.r1d_1.j1e_1.equals(edit.r1d_1.j1e_1)) {
      // Inline function 'kotlin.collections.plusAssign' call
      var element_0 = new Change(ChangeKind$PROGRAM_KIND$getInstance(), edit.r1d_1.f1e_1, edit.r1d_1.g1e_1, edit.r1d_1.j1e_1.l2_1);
      changes.y(element_0);
    }
    if (!equals(snapshot.r1d_1.k1e_1, edit.r1d_1.k1e_1)) {
      var tmp = ChangeKind$PROGRAM_START$getInstance();
      var tmp0_safe_receiver = edit.r1d_1.k1e_1;
      // Inline function 'kotlin.collections.plusAssign' call
      var element_1 = new Change(tmp, edit.r1d_1.f1e_1, edit.r1d_1.g1e_1, tmp0_safe_receiver == null ? null : tmp0_safe_receiver.toString());
      changes.y(element_1);
    }
    return changes;
  }
  function planSlots(snapshot, edit, warnings) {
    // Inline function 'kotlin.collections.mutableListOf' call
    var changes = ArrayList$ArrayList_init_$Create$_0();
    // Inline function 'kotlin.collections.associateBy' call
    var this_0 = snapshot.s1d_1;
    var capacity = coerceAtLeast(mapCapacity(collectionSizeOrDefault(this_0, 10)), 16);
    // Inline function 'kotlin.collections.associateByTo' call
    var destination = LinkedHashMap$LinkedHashMap_init_$Create$(capacity);
    var _iterator__ex2g4s = this_0.t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      var tmp$ret$3 = element.s1e_1;
      destination.j2(tmp$ret$3, element);
    }
    var snapshotSlots = destination;
    // Inline function 'kotlin.collections.map' call
    var this_1 = edit.s1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination_0 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_1, 10));
    var _iterator__ex2g4s_0 = this_1.t();
    while (_iterator__ex2g4s_0.u()) {
      var item = _iterator__ex2g4s_0.v();
      var tmp$ret$6 = item.s1e_1;
      destination_0.y(tmp$ret$6);
    }
    var editSlotIds = toSet(destination_0);
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_1 = edit.s1d_1.t();
    while (_iterator__ex2g4s_1.u()) {
      var element_0 = _iterator__ex2g4s_1.v();
      var old = snapshotSlots.d2(element_0.s1e_1);
      var tmp0 = edit.t1d_1;
      var tmp$ret$9;
      $l$block: {
        // Inline function 'kotlin.collections.firstOrNull' call
        var _iterator__ex2g4s_2 = tmp0.t();
        while (_iterator__ex2g4s_2.u()) {
          var element_1 = _iterator__ex2g4s_2.v();
          if (element_1.d1f_1 === element_0.u1e_1) {
            tmp$ret$9 = element_1;
            break $l$block;
          }
        }
        tmp$ret$9 = null;
      }
      var tmp0_safe_receiver = tmp$ret$9;
      var name = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.e1f_1;
      if (old == null) {
        // Inline function 'kotlin.collections.plusAssign' call
        var element_2 = new Change(ChangeKind$SLOT_ADDED$getInstance(), element_0.s1e_1, name);
        changes.y(element_2);
      } else if (!sameSlot(old, element_0)) {
        // Inline function 'kotlin.collections.plusAssign' call
        var element_3 = new Change(ChangeKind$SLOT_UPDATED$getInstance(), element_0.s1e_1, name);
        changes.y(element_3);
      }
    }
    // Inline function 'kotlin.collections.filter' call
    var tmp0_0 = snapshot.s1d_1;
    // Inline function 'kotlin.collections.filterTo' call
    var destination_1 = ArrayList$ArrayList_init_$Create$_0();
    var _iterator__ex2g4s_3 = tmp0_0.t();
    while (_iterator__ex2g4s_3.u()) {
      var element_4 = _iterator__ex2g4s_3.v();
      if (!editSlotIds.x1(element_4.s1e_1)) {
        destination_1.y(element_4);
      }
    }
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_4 = destination_1.t();
    while (_iterator__ex2g4s_4.u()) {
      var element_5 = _iterator__ex2g4s_4.v();
      var tmp0_1 = snapshot.t1d_1;
      var tmp$ret$18;
      $l$block_0: {
        // Inline function 'kotlin.collections.firstOrNull' call
        var _iterator__ex2g4s_5 = tmp0_1.t();
        while (_iterator__ex2g4s_5.u()) {
          var element_6 = _iterator__ex2g4s_5.v();
          if (element_6.d1f_1 === element_5.u1e_1) {
            tmp$ret$18 = element_6;
            break $l$block_0;
          }
        }
        tmp$ret$18 = null;
      }
      var tmp0_safe_receiver_0 = tmp$ret$18;
      var name_0 = tmp0_safe_receiver_0 == null ? null : tmp0_safe_receiver_0.e1f_1;
      // Inline function 'kotlin.collections.plusAssign' call
      var element_7 = new Change(ChangeKind$SLOT_REMOVED$getInstance(), element_5.s1e_1, name_0);
      changes.y(element_7);
    }
    // Inline function 'kotlin.collections.plusAssign' call
    var elements = keptWorkoutWarnings(snapshot, edit, editSlotIds);
    addAll(warnings, elements);
    return changes;
  }
  function keptWorkoutWarnings(snapshot, edit, editSlotIds) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = edit.s1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var tmp$ret$2 = item.u1e_1;
      destination.y(tmp$ret$2);
    }
    var keptTemplateIds = toSet(destination);
    // Inline function 'kotlin.collections.filter' call
    var tmp0 = snapshot.s1d_1;
    // Inline function 'kotlin.collections.filterTo' call
    var destination_0 = ArrayList$ArrayList_init_$Create$_0();
    var _iterator__ex2g4s_0 = tmp0.t();
    while (_iterator__ex2g4s_0.u()) {
      var element = _iterator__ex2g4s_0.v();
      if (!editSlotIds.x1(element.s1e_1)) {
        destination_0.y(element);
      }
    }
    // Inline function 'kotlin.collections.map' call
    // Inline function 'kotlin.collections.mapTo' call
    var destination_1 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(destination_0, 10));
    var _iterator__ex2g4s_1 = destination_0.t();
    while (_iterator__ex2g4s_1.u()) {
      var item_0 = _iterator__ex2g4s_1.v();
      var tmp$ret$8 = item_0.u1e_1;
      destination_1.y(tmp$ret$8);
    }
    // Inline function 'kotlin.collections.filter' call
    // Inline function 'kotlin.collections.filterTo' call
    var destination_2 = ArrayList$ArrayList_init_$Create$_0();
    var _iterator__ex2g4s_2 = destination_1.t();
    while (_iterator__ex2g4s_2.u()) {
      var element_0 = _iterator__ex2g4s_2.v();
      if (!keptTemplateIds.x1(element_0)) {
        destination_2.y(element_0);
      }
    }
    // Inline function 'kotlin.collections.map' call
    var this_1 = distinct(destination_2);
    // Inline function 'kotlin.collections.mapTo' call
    var destination_3 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_1, 10));
    var _iterator__ex2g4s_3 = this_1.t();
    while (_iterator__ex2g4s_3.u()) {
      var item_1 = _iterator__ex2g4s_3.v();
      var tmp = WarningCode$WORKOUT_KEPT$getInstance();
      var tmp0_0 = snapshot.t1d_1;
      var tmp$ret$15;
      $l$block: {
        // Inline function 'kotlin.collections.firstOrNull' call
        var _iterator__ex2g4s_4 = tmp0_0.t();
        while (_iterator__ex2g4s_4.u()) {
          var element_1 = _iterator__ex2g4s_4.v();
          if (element_1.d1f_1 === item_1) {
            tmp$ret$15 = element_1;
            break $l$block;
          }
        }
        tmp$ret$15 = null;
      }
      var tmp0_safe_receiver = tmp$ret$15;
      var tmp$ret$14 = new PlanWarning(tmp, item_1, tmp0_safe_receiver == null ? null : tmp0_safe_receiver.e1f_1);
      destination_3.y(tmp$ret$14);
    }
    return destination_3;
  }
  function planTemplates(snapshot, edit) {
    // Inline function 'kotlin.collections.associateBy' call
    var this_0 = snapshot.t1d_1;
    var capacity = coerceAtLeast(mapCapacity(collectionSizeOrDefault(this_0, 10)), 16);
    // Inline function 'kotlin.collections.associateByTo' call
    var destination = LinkedHashMap$LinkedHashMap_init_$Create$(capacity);
    var _iterator__ex2g4s = this_0.t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      var tmp$ret$2 = element.d1f_1;
      destination.j2(tmp$ret$2, element);
    }
    var snapshotTemplates = destination;
    // Inline function 'kotlin.collections.mapNotNull' call
    var tmp0 = edit.t1d_1;
    // Inline function 'kotlin.collections.mapNotNullTo' call
    var destination_0 = ArrayList$ArrayList_init_$Create$_0();
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_0 = tmp0.t();
    while (_iterator__ex2g4s_0.u()) {
      var element_0 = _iterator__ex2g4s_0.v();
      var old = snapshotTemplates.d2(element_0.d1f_1);
      var tmp0_safe_receiver = old == null ? new Change(ChangeKind$TEMPLATE_ADDED$getInstance(), element_0.d1f_1, element_0.e1f_1) : !sameTemplate(old, element_0) ? new Change(ChangeKind$TEMPLATE_UPDATED$getInstance(), element_0.d1f_1, element_0.e1f_1) : null;
      if (tmp0_safe_receiver == null)
        null;
      else {
        // Inline function 'kotlin.let' call
        destination_0.y(tmp0_safe_receiver);
      }
    }
    return destination_0;
  }
  function planTemplateExercises(snapshot, edit) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = edit.t1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var tmp$ret$2 = item.d1f_1;
      destination.y(tmp$ret$2);
    }
    var editTemplateIds = toSet(destination);
    // Inline function 'kotlin.collections.map' call
    var this_1 = edit.u1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination_0 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_1, 10));
    var _iterator__ex2g4s_0 = this_1.t();
    while (_iterator__ex2g4s_0.u()) {
      var item_0 = _iterator__ex2g4s_0.v();
      var tmp$ret$5 = item_0.l1f_1;
      destination_0.y(tmp$ret$5);
    }
    var editIds = toSet(destination_0);
    // Inline function 'kotlin.collections.associateBy' call
    var this_2 = snapshot.u1d_1;
    var capacity = coerceAtLeast(mapCapacity(collectionSizeOrDefault(this_2, 10)), 16);
    // Inline function 'kotlin.collections.associateByTo' call
    var destination_1 = LinkedHashMap$LinkedHashMap_init_$Create$(capacity);
    var _iterator__ex2g4s_1 = this_2.t();
    while (_iterator__ex2g4s_1.u()) {
      var element = _iterator__ex2g4s_1.v();
      var tmp$ret$8 = element.l1f_1;
      destination_1.j2(tmp$ret$8, element);
    }
    var snapshotRows = destination_1;
    // Inline function 'kotlin.collections.mapNotNull' call
    var tmp0 = edit.u1d_1;
    // Inline function 'kotlin.collections.mapNotNullTo' call
    var destination_2 = ArrayList$ArrayList_init_$Create$_0();
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_2 = tmp0.t();
    while (_iterator__ex2g4s_2.u()) {
      var element_0 = _iterator__ex2g4s_2.v();
      var old = snapshotRows.d2(element_0.l1f_1);
      var tmp0_safe_receiver = old == null ? new Change(ChangeKind$TEMPLATE_EXERCISE_ADDED$getInstance(), element_0.l1f_1, null) : !sameTemplateExercise(old, element_0) ? new Change(ChangeKind$TEMPLATE_EXERCISE_UPDATED$getInstance(), element_0.l1f_1, null) : null;
      if (tmp0_safe_receiver == null)
        null;
      else {
        // Inline function 'kotlin.let' call
        destination_2.y(tmp0_safe_receiver);
      }
    }
    var changed = destination_2;
    // Inline function 'kotlin.collections.filter' call
    var tmp0_0 = snapshot.u1d_1;
    // Inline function 'kotlin.collections.filterTo' call
    var destination_3 = ArrayList$ArrayList_init_$Create$_0();
    var _iterator__ex2g4s_3 = tmp0_0.t();
    while (_iterator__ex2g4s_3.u()) {
      var element_1 = _iterator__ex2g4s_3.v();
      if (!editIds.x1(element_1.l1f_1) && editTemplateIds.x1(element_1.m1f_1)) {
        destination_3.y(element_1);
      }
    }
    // Inline function 'kotlin.collections.map' call
    // Inline function 'kotlin.collections.mapTo' call
    var destination_4 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(destination_3, 10));
    var _iterator__ex2g4s_4 = destination_3.t();
    while (_iterator__ex2g4s_4.u()) {
      var item_1 = _iterator__ex2g4s_4.v();
      var tmp$ret$21 = new Change(ChangeKind$TEMPLATE_EXERCISE_REMOVED$getInstance(), item_1.l1f_1, null);
      destination_4.y(tmp$ret$21);
    }
    var removed = destination_4;
    return plus(changed, removed);
  }
  function planSets(snapshot, edit) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = edit.u1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var tmp$ret$2 = item.l1f_1;
      destination.y(tmp$ret$2);
    }
    var editExerciseIds = toSet(destination);
    // Inline function 'kotlin.collections.map' call
    var this_1 = edit.v1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination_0 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_1, 10));
    var _iterator__ex2g4s_0 = this_1.t();
    while (_iterator__ex2g4s_0.u()) {
      var item_0 = _iterator__ex2g4s_0.v();
      var tmp$ret$5 = item_0.a1g_1;
      destination_0.y(tmp$ret$5);
    }
    var editIds = toSet(destination_0);
    // Inline function 'kotlin.collections.associateBy' call
    var this_2 = snapshot.v1d_1;
    var capacity = coerceAtLeast(mapCapacity(collectionSizeOrDefault(this_2, 10)), 16);
    // Inline function 'kotlin.collections.associateByTo' call
    var destination_1 = LinkedHashMap$LinkedHashMap_init_$Create$(capacity);
    var _iterator__ex2g4s_1 = this_2.t();
    while (_iterator__ex2g4s_1.u()) {
      var element = _iterator__ex2g4s_1.v();
      var tmp$ret$8 = element.a1g_1;
      destination_1.j2(tmp$ret$8, element);
    }
    var snapshotSets = destination_1;
    // Inline function 'kotlin.collections.mapNotNull' call
    var tmp0 = edit.v1d_1;
    // Inline function 'kotlin.collections.mapNotNullTo' call
    var destination_2 = ArrayList$ArrayList_init_$Create$_0();
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_2 = tmp0.t();
    while (_iterator__ex2g4s_2.u()) {
      var element_0 = _iterator__ex2g4s_2.v();
      var old = snapshotSets.d2(element_0.a1g_1);
      var tmp0_safe_receiver = old == null ? new Change(ChangeKind$SET_ADDED$getInstance(), element_0.a1g_1, null) : !sameSet(old, element_0) ? new Change(ChangeKind$SET_UPDATED$getInstance(), element_0.a1g_1, null) : null;
      if (tmp0_safe_receiver == null)
        null;
      else {
        // Inline function 'kotlin.let' call
        destination_2.y(tmp0_safe_receiver);
      }
    }
    var changed = destination_2;
    // Inline function 'kotlin.collections.filter' call
    var tmp0_0 = snapshot.v1d_1;
    // Inline function 'kotlin.collections.filterTo' call
    var destination_3 = ArrayList$ArrayList_init_$Create$_0();
    var _iterator__ex2g4s_3 = tmp0_0.t();
    while (_iterator__ex2g4s_3.u()) {
      var element_1 = _iterator__ex2g4s_3.v();
      if (!editIds.x1(element_1.a1g_1) && editExerciseIds.x1(element_1.b1g_1)) {
        destination_3.y(element_1);
      }
    }
    // Inline function 'kotlin.collections.map' call
    // Inline function 'kotlin.collections.mapTo' call
    var destination_4 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(destination_3, 10));
    var _iterator__ex2g4s_4 = destination_3.t();
    while (_iterator__ex2g4s_4.u()) {
      var item_1 = _iterator__ex2g4s_4.v();
      var tmp$ret$21 = new Change(ChangeKind$SET_REMOVED$getInstance(), item_1.a1g_1, null);
      destination_4.y(tmp$ret$21);
    }
    var removed = destination_4;
    return plus(changed, removed);
  }
  function planExercises(snapshot, edit, warnings) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = snapshot.w1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var tmp$ret$2 = item.s1g_1;
      destination.y(tmp$ret$2);
    }
    var known = toSet(destination);
    // Inline function 'kotlin.collections.filter' call
    var tmp0 = edit.w1d_1;
    // Inline function 'kotlin.collections.filterTo' call
    var destination_0 = ArrayList$ArrayList_init_$Create$_0();
    var _iterator__ex2g4s_0 = tmp0.t();
    while (_iterator__ex2g4s_0.u()) {
      var element = _iterator__ex2g4s_0.v();
      if (!known.x1(element.s1g_1)) {
        destination_0.y(element);
      }
    }
    var added = destination_0;
    // Inline function 'kotlin.collections.map' call
    // Inline function 'kotlin.collections.mapTo' call
    var destination_1 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(added, 10));
    var _iterator__ex2g4s_1 = added.t();
    while (_iterator__ex2g4s_1.u()) {
      var item_0 = _iterator__ex2g4s_1.v();
      var tmp$ret$8 = new PlanWarning(WarningCode$NEW_MOVEMENT$getInstance(), item_0.s1g_1, item_0.t1g_1);
      destination_1.y(tmp$ret$8);
    }
    // Inline function 'kotlin.collections.plusAssign' call
    addAll(warnings, destination_1);
    // Inline function 'kotlin.collections.map' call
    // Inline function 'kotlin.collections.mapTo' call
    var destination_2 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(added, 10));
    var _iterator__ex2g4s_2 = added.t();
    while (_iterator__ex2g4s_2.u()) {
      var item_1 = _iterator__ex2g4s_2.v();
      var tmp$ret$12 = new Change(ChangeKind$EXERCISE_ADDED$getInstance(), item_1.s1g_1, item_1.t1g_1);
      destination_2.y(tmp$ret$12);
    }
    return destination_2;
  }
  function latestWrite(document) {
    var latest = {_v: document.r1d_1.m1e_1};
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s = document.s1d_1.t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      latestWrite$consider(latest, element.z1e_1);
    }
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_0 = document.t1d_1.t();
    while (_iterator__ex2g4s_0.u()) {
      var element_0 = _iterator__ex2g4s_0.v();
      latestWrite$consider(latest, element_0.h1f_1);
    }
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_1 = document.u1d_1.t();
    while (_iterator__ex2g4s_1.u()) {
      var element_1 = _iterator__ex2g4s_1.v();
      latestWrite$consider(latest, element_1.u1f_1);
    }
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_2 = document.v1d_1.t();
    while (_iterator__ex2g4s_2.u()) {
      var element_2 = _iterator__ex2g4s_2.v();
      latestWrite$consider(latest, element_2.n1g_1);
    }
    return latest._v;
  }
  function sameSlot(a, b) {
    return a.t1e_1 === b.t1e_1 && a.u1e_1 === b.u1e_1 && a.v1e_1 === b.v1e_1 && equals(a.w1e_1, b.w1e_1) && a.x1e_1 == b.x1e_1;
  }
  function sameTemplate(a, b) {
    return a.e1f_1 === b.e1f_1 && a.f1f_1 == b.f1f_1;
  }
  function sameTemplateExercise(a, b) {
    return a.m1f_1 === b.m1f_1 && a.n1f_1 === b.n1f_1 && a.o1f_1 === b.o1f_1 && a.p1f_1 == b.p1f_1 && a.q1f_1 == b.q1f_1 && a.r1f_1 == b.r1f_1 && a.s1f_1 == b.s1f_1;
  }
  function sameSet(a, b) {
    return a.b1g_1 === b.b1g_1 && a.c1g_1 === b.c1g_1 && a.d1g_1.equals(b.d1g_1) && equals(a.e1g_1, b.e1g_1) && equals(a.f1g_1, b.f1g_1) && a.g1g_1 == b.g1g_1 && a.h1g_1 == b.h1g_1 && a.i1g_1 == b.i1g_1 && a.k1g_1 == b.k1g_1 && equals(a.j1g_1, b.j1g_1) && a.l1g_1 == b.l1g_1;
  }
  function latestWrite$consider(latest, time) {
    if (compare(time, latest._v) > 0) {
      latest._v = time;
    }
  }
  function Refusal(sink) {
    this.m1h_1 = sink;
  }
  protoOf(Refusal).n1h = function (code, path, detail) {
    this.m1h_1(code, path, detail);
  };
  protoOf(Refusal).o1h = function (code, path, detail, $super) {
    path = path === VOID ? '' : path;
    detail = detail === VOID ? null : detail;
    var tmp;
    if ($super === VOID) {
      this.n1h(code, path, detail);
      tmp = Unit$instance;
    } else {
      tmp = $super.n1h.call(this, code, path, detail);
    }
    return tmp;
  };
  function validate(document) {
    // Inline function 'kotlin.collections.mutableListOf' call
    var problems = ArrayList$ArrayList_init_$Create$_0();
    var refuse = new Refusal(validate$lambda(problems));
    if (isBlank(document.r1d_1.f1e_1)) {
      refuse.o1h(ProblemCode$MALFORMED$getInstance(), 'program.id');
    }
    if (isBlank(document.r1d_1.g1e_1)) {
      refuse.o1h(ProblemCode$EMPTY_NAME$getInstance(), 'program.name');
    }
    validateDuplicates(document, refuse);
    validateTemplates(document, refuse);
    validateExercises(document, refuse);
    validateSlots(document, refuse);
    validateTemplateExercises(document, refuse);
    validateSets(document, refuse);
    return problems;
  }
  function validateDuplicates(document, refuse) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = document.t1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var tmp$ret$2 = item.d1f_1;
      destination.y(tmp$ret$2);
    }
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_0 = duplicates(destination).t();
    while (_iterator__ex2g4s_0.u()) {
      var element = _iterator__ex2g4s_0.v();
      refuse.n1h(ProblemCode$DUPLICATE_ID$getInstance(), 'templates', element);
    }
    // Inline function 'kotlin.collections.map' call
    var this_1 = document.s1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination_0 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_1, 10));
    var _iterator__ex2g4s_1 = this_1.t();
    while (_iterator__ex2g4s_1.u()) {
      var item_0 = _iterator__ex2g4s_1.v();
      var tmp$ret$7 = item_0.s1e_1;
      destination_0.y(tmp$ret$7);
    }
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_2 = duplicates(destination_0).t();
    while (_iterator__ex2g4s_2.u()) {
      var element_0 = _iterator__ex2g4s_2.v();
      refuse.n1h(ProblemCode$DUPLICATE_ID$getInstance(), 'slots', element_0);
    }
    // Inline function 'kotlin.collections.map' call
    var this_2 = document.u1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination_1 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_2, 10));
    var _iterator__ex2g4s_3 = this_2.t();
    while (_iterator__ex2g4s_3.u()) {
      var item_1 = _iterator__ex2g4s_3.v();
      var tmp$ret$12 = item_1.l1f_1;
      destination_1.y(tmp$ret$12);
    }
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_4 = duplicates(destination_1).t();
    while (_iterator__ex2g4s_4.u()) {
      var element_1 = _iterator__ex2g4s_4.v();
      refuse.n1h(ProblemCode$DUPLICATE_ID$getInstance(), 'templateExercises', element_1);
    }
    // Inline function 'kotlin.collections.map' call
    var this_3 = document.v1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination_2 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_3, 10));
    var _iterator__ex2g4s_5 = this_3.t();
    while (_iterator__ex2g4s_5.u()) {
      var item_2 = _iterator__ex2g4s_5.v();
      var tmp$ret$17 = item_2.a1g_1;
      destination_2.y(tmp$ret$17);
    }
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_6 = duplicates(destination_2).t();
    while (_iterator__ex2g4s_6.u()) {
      var element_2 = _iterator__ex2g4s_6.v();
      refuse.n1h(ProblemCode$DUPLICATE_ID$getInstance(), 'templateSets', element_2);
    }
    // Inline function 'kotlin.collections.map' call
    var this_4 = document.w1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination_3 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_4, 10));
    var _iterator__ex2g4s_7 = this_4.t();
    while (_iterator__ex2g4s_7.u()) {
      var item_3 = _iterator__ex2g4s_7.v();
      var tmp$ret$22 = item_3.s1g_1;
      destination_3.y(tmp$ret$22);
    }
    // Inline function 'kotlin.collections.forEach' call
    var _iterator__ex2g4s_8 = duplicates(destination_3).t();
    while (_iterator__ex2g4s_8.u()) {
      var element_3 = _iterator__ex2g4s_8.v();
      refuse.n1h(ProblemCode$DUPLICATE_ID$getInstance(), 'exercises', element_3);
    }
  }
  function validateTemplates(document, refuse) {
    // Inline function 'kotlin.collections.forEachIndexed' call
    var index = 0;
    var _iterator__ex2g4s = document.t1d_1.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      var index_0 = checkIndexOverflow(_unary__edvuaz);
      if (isBlank(item.e1f_1)) {
        refuse.o1h(ProblemCode$EMPTY_NAME$getInstance(), 'templates[' + index_0 + '].name');
      }
    }
  }
  function validateExercises(document, refuse) {
    // Inline function 'kotlin.collections.forEachIndexed' call
    var index = 0;
    var _iterator__ex2g4s = document.w1d_1.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      var index_0 = checkIndexOverflow(_unary__edvuaz);
      if (isBlank(item.t1g_1)) {
        refuse.o1h(ProblemCode$EMPTY_NAME$getInstance(), 'exercises[' + index_0 + '].name');
      }
      if (!(item.g1h_1 === 'MOVEMENT') && !(item.g1h_1 === 'CATEGORY')) {
        refuse.n1h(ProblemCode$MALFORMED$getInstance(), 'exercises[' + index_0 + '].rowKind', item.g1h_1);
      }
    }
  }
  function validateSlots(document, refuse) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = document.t1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var tmp$ret$2 = item.d1f_1;
      destination.y(tmp$ret$2);
    }
    var templateIds = toSet(destination);
    var tmp0 = document.s1d_1;
    var tmp$ret$3;
    $l$block: {
      // Inline function 'kotlin.collections.count' call
      var tmp;
      if (isInterface(tmp0, Collection)) {
        tmp = tmp0.r();
      } else {
        tmp = false;
      }
      if (tmp) {
        tmp$ret$3 = 0;
        break $l$block;
      }
      var count = 0;
      var _iterator__ex2g4s_0 = tmp0.t();
      while (_iterator__ex2g4s_0.u()) {
        var element = _iterator__ex2g4s_0.v();
        if (!(element.x1e_1 == null)) {
          count = count + 1 | 0;
          checkCountOverflow(count);
        }
      }
      tmp$ret$3 = count;
    }
    var phased = tmp$ret$3;
    if (1 <= phased ? phased < document.s1d_1.z() : false) {
      refuse.o1h(ProblemCode$INVALID_PHASE$getInstance(), 'slots');
    }
    // Inline function 'kotlin.collections.forEachIndexed' call
    var index = 0;
    var _iterator__ex2g4s_1 = document.s1d_1.t();
    while (_iterator__ex2g4s_1.u()) {
      var item_0 = _iterator__ex2g4s_1.v();
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      var index_0 = checkIndexOverflow(_unary__edvuaz);
      if (!(item_0.t1e_1 === document.r1d_1.f1e_1)) {
        refuse.n1h(ProblemCode$MALFORMED$getInstance(), 'slots[' + index_0 + '].programId', item_0.t1e_1);
      }
      if (!templateIds.x1(item_0.u1e_1)) {
        refuse.n1h(ProblemCode$DANGLING_SLOT_TEMPLATE$getInstance(), 'slots[' + index_0 + '].templateId', item_0.u1e_1);
      }
      if (item_0.v1e_1 < 0) {
        refuse.o1h(ProblemCode$INVALID_POSITION$getInstance(), 'slots[' + index_0 + '].position');
      }
      var tmp0_safe_receiver = item_0.x1e_1;
      if (tmp0_safe_receiver == null)
        null;
      else {
        // Inline function 'kotlin.let' call
        if (tmp0_safe_receiver < 1) {
          refuse.n1h(ProblemCode$INVALID_PHASE$getInstance(), 'slots[' + index_0 + '].phaseWeek', tmp0_safe_receiver.toString());
        }
      }
    }
    // Inline function 'kotlin.collections.groupBy' call
    var tmp0_0 = document.s1d_1;
    // Inline function 'kotlin.collections.groupByTo' call
    var destination_0 = LinkedHashMap$LinkedHashMap_init_$Create$_0();
    var _iterator__ex2g4s_2 = tmp0_0.t();
    while (_iterator__ex2g4s_2.u()) {
      var element_0 = _iterator__ex2g4s_2.v();
      var key = element_0.x1e_1;
      // Inline function 'kotlin.collections.getOrPut' call
      var value = destination_0.d2(key);
      var tmp_0;
      if (value == null) {
        var answer = ArrayList$ArrayList_init_$Create$_0();
        destination_0.j2(key, answer);
        tmp_0 = answer;
      } else {
        tmp_0 = value;
      }
      var list = tmp_0;
      list.y(element_0);
    }
    // Inline function 'kotlin.collections.forEach' call
    // Inline function 'kotlin.collections.iterator' call
    var _iterator__ex2g4s_3 = destination_0.g2().t();
    while (_iterator__ex2g4s_3.u()) {
      var element_1 = _iterator__ex2g4s_3.v();
      // Inline function 'kotlin.collections.component1' call
      var week = element_1.z1();
      // Inline function 'kotlin.collections.component2' call
      var rows = element_1.a2();
      // Inline function 'kotlin.collections.map' call
      // Inline function 'kotlin.collections.mapTo' call
      var destination_1 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(rows, 10));
      var _iterator__ex2g4s_4 = rows.t();
      while (_iterator__ex2g4s_4.u()) {
        var item_1 = _iterator__ex2g4s_4.v();
        var tmp$ret$21 = item_1.v1e_1;
        destination_1.y(tmp$ret$21);
      }
      // Inline function 'kotlin.collections.forEach' call
      var _iterator__ex2g4s_5 = duplicates(destination_1).t();
      while (_iterator__ex2g4s_5.u()) {
        var element_2 = _iterator__ex2g4s_5.v();
        var tmp_1 = ProblemCode$INVALID_POSITION$getInstance();
        refuse.n1h(tmp_1, 'slots', toString(week == null ? 'weekly' : week) + '/' + element_2);
      }
    }
  }
  function validateTemplateExercises(document, refuse) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = document.t1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var tmp$ret$2 = item.d1f_1;
      destination.y(tmp$ret$2);
    }
    var templateIds = toSet(destination);
    // Inline function 'kotlin.collections.associateBy' call
    var this_1 = document.w1d_1;
    var capacity = coerceAtLeast(mapCapacity(collectionSizeOrDefault(this_1, 10)), 16);
    // Inline function 'kotlin.collections.associateByTo' call
    var destination_0 = LinkedHashMap$LinkedHashMap_init_$Create$(capacity);
    var _iterator__ex2g4s_0 = this_1.t();
    while (_iterator__ex2g4s_0.u()) {
      var element = _iterator__ex2g4s_0.v();
      var tmp$ret$5 = element.s1g_1;
      destination_0.j2(tmp$ret$5, element);
    }
    var exerciseById = destination_0;
    // Inline function 'kotlin.collections.forEachIndexed' call
    var index = 0;
    var _iterator__ex2g4s_1 = document.u1d_1.t();
    while (_iterator__ex2g4s_1.u()) {
      var item_0 = _iterator__ex2g4s_1.v();
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      var path = 'templateExercises[' + checkIndexOverflow(_unary__edvuaz) + ']';
      if (!templateIds.x1(item_0.m1f_1)) {
        refuse.n1h(ProblemCode$DANGLING_TEMPLATE_EXERCISE$getInstance(), path + '.templateId', item_0.m1f_1);
      }
      var tmp0_safe_receiver = exerciseById.d2(item_0.n1f_1);
      if (!((tmp0_safe_receiver == null ? null : tmp0_safe_receiver.g1h_1) === 'MOVEMENT')) {
        refuse.n1h(ProblemCode$DANGLING_EXERCISE$getInstance(), path + '.exerciseId', item_0.n1f_1);
      }
      if (item_0.o1f_1 < 0) {
        refuse.o1h(ProblemCode$INVALID_POSITION$getInstance(), path + '.position');
      }
      var tmp1_safe_receiver = item_0.p1f_1;
      if (tmp1_safe_receiver == null)
        null;
      else {
        // Inline function 'kotlin.let' call
        if (tmp1_safe_receiver < 0 || tmp1_safe_receiver > 3600) {
          refuse.o1h(ProblemCode$INVALID_REST$getInstance(), path + '.restSeconds');
        }
      }
      var tmp2_safe_receiver = item_0.r1f_1;
      if (tmp2_safe_receiver == null)
        null;
      else {
        // Inline function 'kotlin.let' call
        if (!(2 <= tmp2_safe_receiver ? tmp2_safe_receiver <= 20 : false)) {
          refuse.o1h(ProblemCode$INVALID_RPE$getInstance(), path + '.targetRpeHalves');
        }
      }
    }
    // Inline function 'kotlin.collections.groupBy' call
    var tmp0 = document.u1d_1;
    // Inline function 'kotlin.collections.groupByTo' call
    var destination_1 = LinkedHashMap$LinkedHashMap_init_$Create$_0();
    var _iterator__ex2g4s_2 = tmp0.t();
    while (_iterator__ex2g4s_2.u()) {
      var element_0 = _iterator__ex2g4s_2.v();
      var key = element_0.m1f_1;
      // Inline function 'kotlin.collections.getOrPut' call
      var value = destination_1.d2(key);
      var tmp;
      if (value == null) {
        var answer = ArrayList$ArrayList_init_$Create$_0();
        destination_1.j2(key, answer);
        tmp = answer;
      } else {
        tmp = value;
      }
      var list = tmp;
      list.y(element_0);
    }
    // Inline function 'kotlin.collections.forEach' call
    // Inline function 'kotlin.collections.iterator' call
    var _iterator__ex2g4s_3 = destination_1.g2().t();
    while (_iterator__ex2g4s_3.u()) {
      var element_1 = _iterator__ex2g4s_3.v();
      // Inline function 'kotlin.collections.component1' call
      var templateId = element_1.z1();
      // Inline function 'kotlin.collections.component2' call
      var rows = element_1.a2();
      // Inline function 'kotlin.collections.map' call
      // Inline function 'kotlin.collections.mapTo' call
      var destination_2 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(rows, 10));
      var _iterator__ex2g4s_4 = rows.t();
      while (_iterator__ex2g4s_4.u()) {
        var item_1 = _iterator__ex2g4s_4.v();
        var tmp$ret$24 = item_1.o1f_1;
        destination_2.y(tmp$ret$24);
      }
      // Inline function 'kotlin.collections.forEach' call
      var _iterator__ex2g4s_5 = duplicates(destination_2).t();
      while (_iterator__ex2g4s_5.u()) {
        var element_2 = _iterator__ex2g4s_5.v();
        refuse.n1h(ProblemCode$INVALID_POSITION$getInstance(), 'templateExercises', templateId + '/' + element_2);
      }
    }
  }
  function validateSets(document, refuse) {
    validateSetTargets(document, refuse);
    validateSetIndexes(document, refuse);
  }
  function validateSetTargets(document, refuse) {
    // Inline function 'kotlin.collections.map' call
    var this_0 = document.u1d_1;
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var tmp$ret$2 = item.l1f_1;
      destination.y(tmp$ret$2);
    }
    var plannedIds = toSet(destination);
    // Inline function 'kotlin.collections.forEachIndexed' call
    var index = 0;
    var _iterator__ex2g4s_0 = document.v1d_1.t();
    while (_iterator__ex2g4s_0.u()) {
      var item_0 = _iterator__ex2g4s_0.v();
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      var path = 'templateSets[' + checkIndexOverflow(_unary__edvuaz) + ']';
      if (!plannedIds.x1(item_0.b1g_1)) {
        refuse.n1h(ProblemCode$DANGLING_SET$getInstance(), path + '.templateExerciseId', item_0.b1g_1);
      }
      if (item_0.c1g_1 < 0) {
        refuse.o1h(ProblemCode$INVALID_SET_INDEX$getInstance(), path + '.setIndex');
      }
      var tmp0_elvis_lhs = item_0.e1g_1;
      if (compare(tmp0_elvis_lhs == null ? new Long(0, 0) : tmp0_elvis_lhs, new Long(0, 0)) < 0) {
        refuse.o1h(ProblemCode$INVALID_LOAD$getInstance(), path + '.targetWeightGrams');
      }
      var tmp1_elvis_lhs = item_0.f1g_1;
      if (compare(tmp1_elvis_lhs == null ? new Long(0, 0) : tmp1_elvis_lhs, new Long(0, 0)) < 0) {
        refuse.o1h(ProblemCode$INVALID_LOAD$getInstance(), path + '.targetAssistanceGrams');
      }
      var tmp2_elvis_lhs = item_0.j1g_1;
      if (compare(tmp2_elvis_lhs == null ? new Long(0, 0) : tmp2_elvis_lhs, new Long(0, 0)) < 0) {
        refuse.o1h(ProblemCode$INVALID_LOAD$getInstance(), path + '.dropValueGrams');
      }
      validateReps(item_0, path, refuse);
      validateHold(item_0, path, refuse);
    }
  }
  function validateHold(set, path, refuse) {
    var tmp0_elvis_lhs = set.k1g_1;
    var tmp;
    if (tmp0_elvis_lhs == null) {
      return Unit$instance;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    var hold = tmp;
    if (!(1 <= hold ? hold <= 86400 : false)) {
      refuse.o1h(ProblemCode$INVALID_HOLD$getInstance(), path + '.targetDurationSeconds');
    }
    if (!(set.g1g_1 == null) || !(set.h1g_1 == null)) {
      refuse.o1h(ProblemCode$COUNTED_AND_HELD$getInstance(), path);
    }
  }
  function validateReps(set, path, refuse) {
    var tmp0_safe_receiver = set.g1g_1;
    if (tmp0_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      if (!(1 <= tmp0_safe_receiver ? tmp0_safe_receiver <= 10000 : false)) {
        refuse.o1h(ProblemCode$INVALID_REPS$getInstance(), path + '.targetRepsMin');
      }
    }
    var tmp1_safe_receiver = set.h1g_1;
    if (tmp1_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      if (!(1 <= tmp1_safe_receiver ? tmp1_safe_receiver <= 10000 : false)) {
        refuse.o1h(ProblemCode$INVALID_REPS$getInstance(), path + '.targetRepsMax');
      }
    }
    var min = set.g1g_1;
    var max = set.h1g_1;
    if (!(min == null) && !(max == null) && min > max) {
      refuse.o1h(ProblemCode$INVALID_REPS$getInstance(), path);
    }
    var tmp2_safe_receiver = set.i1g_1;
    if (tmp2_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      if (!(1 <= tmp2_safe_receiver ? tmp2_safe_receiver <= 10000 : false)) {
        refuse.o1h(ProblemCode$INVALID_REPS$getInstance(), path + '.targetRepsCurrent');
      }
      if (!(max == null) && tmp2_safe_receiver > max) {
        refuse.o1h(ProblemCode$INVALID_REPS$getInstance(), path + '.targetRepsCurrent');
      }
      if (!(min == null) && tmp2_safe_receiver < min) {
        refuse.o1h(ProblemCode$INVALID_REPS$getInstance(), path + '.targetRepsCurrent');
      }
    }
  }
  function validateSetIndexes(document, refuse) {
    // Inline function 'kotlin.collections.groupBy' call
    var tmp0 = document.v1d_1;
    // Inline function 'kotlin.collections.groupByTo' call
    var destination = LinkedHashMap$LinkedHashMap_init_$Create$_0();
    var _iterator__ex2g4s = tmp0.t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      var key = element.b1g_1;
      // Inline function 'kotlin.collections.getOrPut' call
      var value = destination.d2(key);
      var tmp;
      if (value == null) {
        var answer = ArrayList$ArrayList_init_$Create$_0();
        destination.j2(key, answer);
        tmp = answer;
      } else {
        tmp = value;
      }
      var list = tmp;
      list.y(element);
    }
    // Inline function 'kotlin.collections.forEach' call
    // Inline function 'kotlin.collections.iterator' call
    var _iterator__ex2g4s_0 = destination.g2().t();
    while (_iterator__ex2g4s_0.u()) {
      var element_0 = _iterator__ex2g4s_0.v();
      // Inline function 'kotlin.collections.component1' call
      var plannedId = element_0.z1();
      // Inline function 'kotlin.collections.component2' call
      var rows = element_0.a2();
      // Inline function 'kotlin.collections.map' call
      // Inline function 'kotlin.collections.mapTo' call
      var destination_0 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(rows, 10));
      var _iterator__ex2g4s_1 = rows.t();
      while (_iterator__ex2g4s_1.u()) {
        var item = _iterator__ex2g4s_1.v();
        var tmp$ret$12 = item.c1g_1;
        destination_0.y(tmp$ret$12);
      }
      // Inline function 'kotlin.collections.forEach' call
      var _iterator__ex2g4s_2 = duplicates(destination_0).t();
      while (_iterator__ex2g4s_2.u()) {
        var element_1 = _iterator__ex2g4s_2.v();
        refuse.n1h(ProblemCode$INVALID_SET_INDEX$getInstance(), 'templateSets', plannedId + '/' + element_1);
      }
      // Inline function 'kotlin.collections.sortedBy' call
      // Inline function 'kotlin.comparisons.compareBy' call
      var tmp_0 = validateSetIndexes$lambda;
      var tmp$ret$16 = new sam$kotlin_Comparator$0(tmp_0);
      var tmp$ret$15 = sortedWith(rows, tmp$ret$16);
      validateRuns(tmp$ret$15, plannedId, refuse);
    }
  }
  function validateRuns(ordered, plannedId, refuse) {
    // Inline function 'kotlin.collections.forEachIndexed' call
    var index = 0;
    var _iterator__ex2g4s = ordered.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      var tmp0 = checkIndexOverflow(_unary__edvuaz);
      $l$block: {
        var path = 'templateSets(' + plannedId + ')[' + tmp0 + ']';
        var tmp;
        var tmp0_elvis_lhs = item.j1g_1;
        if (compare(tmp0_elvis_lhs == null ? new Long(0, 0) : tmp0_elvis_lhs, new Long(0, 0)) > 0) {
          tmp = !item.d1g_1.equals(ProgramSetRole$DROP$getInstance());
        } else {
          tmp = false;
        }
        if (tmp) {
          refuse.n1h(ProblemCode$DROP_VALUE_ON_NOT_DROP$getInstance(), path, null);
        }
        if (!item.d1g_1.l1h()) {
          break $l$block;
        }
        if (carriesTargets(item)) {
          refuse.n1h(ProblemCode$RUNG_CARRIES_TARGETS$getInstance(), path, null);
        }
        refuseRungShape(item, getOrNull(ordered, tmp0 - 1 | 0), path, refuse);
      }
    }
  }
  function refuseRungShape(set, above, path, refuse) {
    var tmp0_elvis_lhs = set.j1g_1;
    var value = tmp0_elvis_lhs == null ? new Long(0, 0) : tmp0_elvis_lhs;
    if (above == null) {
      refuse.n1h(ProblemCode$RUNG_WITHOUT_ANCHOR$getInstance(), path, null);
    } else if (above.d1g_1.equals(ProgramSetRole$WARMUP$getInstance())) {
      refuse.n1h(ProblemCode$RUNG_UNDER_WARMUP$getInstance(), path, null);
    } else if (!above.d1g_1.l1h()) {
      if (!set.d1g_1.equals(ProgramSetRole$DROP$getInstance()))
        return Unit$instance;
      if (compare(value, new Long(0, 0)) <= 0) {
        refuse.n1h(ProblemCode$RUNG_WITHOUT_VALUE$getInstance(), path, null);
      }
      if (!carriesLoad(above)) {
        refuse.n1h(ProblemCode$DROP_WITHOUT_LOAD$getInstance(), path, null);
      }
    } else {
      if (compare(value, new Long(0, 0)) > 0) {
        refuse.n1h(ProblemCode$DROP_VALUE_ON_LATER_RUNG$getInstance(), path, null);
      }
      if (!above.d1g_1.equals(set.d1g_1)) {
        refuse.n1h(ProblemCode$RUN_MIXES_KINDS$getInstance(), path, null);
      }
    }
  }
  function carriesTargets(_this__u8e3s4) {
    return carriesLoad(_this__u8e3s4) || carriesReps(_this__u8e3s4) || !(_this__u8e3s4.k1g_1 == null);
  }
  function carriesLoad(_this__u8e3s4) {
    return !(_this__u8e3s4.e1g_1 == null) || !(_this__u8e3s4.f1g_1 == null);
  }
  function carriesReps(_this__u8e3s4) {
    return !(_this__u8e3s4.g1g_1 == null) || !(_this__u8e3s4.h1g_1 == null) || !(_this__u8e3s4.i1g_1 == null);
  }
  function duplicates(ids) {
    // Inline function 'kotlin.collections.groupingBy' call
    var tmp$ret$0 = new duplicates$$inlined$groupingBy$1(ids);
    // Inline function 'kotlin.collections.filterValues' call
    var this_0 = eachCount(tmp$ret$0);
    var result = LinkedHashMap$LinkedHashMap_init_$Create$_0();
    // Inline function 'kotlin.collections.iterator' call
    var _iterator__ex2g4s = this_0.g2().t();
    while (_iterator__ex2g4s.u()) {
      var entry = _iterator__ex2g4s.v();
      if (entry.a2() > 1) {
        result.j2(entry.z1(), entry.a2());
      }
    }
    // Inline function 'kotlin.collections.map' call
    var this_1 = result.e2();
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_1, 10));
    var _iterator__ex2g4s_0 = this_1.t();
    while (_iterator__ex2g4s_0.u()) {
      var item = _iterator__ex2g4s_0.v();
      var tmp$ret$6 = toString(item);
      destination.y(tmp$ret$6);
    }
    return destination;
  }
  function sam$kotlin_Comparator$0(function_0) {
    this.p1h_1 = function_0;
  }
  protoOf(sam$kotlin_Comparator$0).x9 = function (a, b) {
    return this.p1h_1(a, b);
  };
  protoOf(sam$kotlin_Comparator$0).compare = function (a, b) {
    return this.x9(a, b);
  };
  protoOf(sam$kotlin_Comparator$0).v2 = function () {
    return this.p1h_1;
  };
  protoOf(sam$kotlin_Comparator$0).equals = function (other) {
    var tmp;
    if (!(other == null) && isInterface(other, Comparator)) {
      var tmp_0;
      if (!(other == null) && isInterface(other, FunctionAdapter)) {
        tmp_0 = equals(this.v2(), other.v2());
      } else {
        tmp_0 = false;
      }
      tmp = tmp_0;
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(sam$kotlin_Comparator$0).hashCode = function () {
    return hashCode(this.v2());
  };
  function validate$lambda($problems) {
    return function (code, path, detail) {
      var tmp0 = $problems;
      // Inline function 'kotlin.collections.plusAssign' call
      var element = new ProgramProblem(code, path, detail);
      tmp0.y(element);
      return Unit$instance;
    };
  }
  function validateSetIndexes$lambda(a, b) {
    // Inline function 'kotlin.comparisons.compareValuesBy' call
    var tmp = a.c1g_1;
    var tmp$ret$2 = b.c1g_1;
    return compareValues(tmp, tmp$ret$2);
  }
  function duplicates$$inlined$groupingBy$1($this) {
    this.q1h_1 = $this;
  }
  protoOf(duplicates$$inlined$groupingBy$1).k3 = function () {
    return this.q1h_1.t();
  };
  protoOf(duplicates$$inlined$groupingBy$1).r1h = function (element) {
    return element;
  };
  protoOf(duplicates$$inlined$groupingBy$1).l3 = function (element) {
    return this.r1h(element);
  };
  //region block: post-declaration
  protoOf(ProblemOut$$serializer).tq = typeParametersSerializers;
  protoOf(ChangeOut$$serializer).tq = typeParametersSerializers;
  protoOf(WarningOut$$serializer).tq = typeParametersSerializers;
  protoOf(ValidateOut$$serializer).tq = typeParametersSerializers;
  protoOf(PlanOut$$serializer).tq = typeParametersSerializers;
  protoOf(ProgramDocument$$serializer).tq = typeParametersSerializers;
  protoOf(EditMarker$$serializer).tq = typeParametersSerializers;
  protoOf(ProgramDto$$serializer).tq = typeParametersSerializers;
  protoOf(ProgramSlotDto$$serializer).tq = typeParametersSerializers;
  protoOf(TemplateDto$$serializer).tq = typeParametersSerializers;
  protoOf(TemplateExerciseDto$$serializer).tq = typeParametersSerializers;
  protoOf(TemplateSetDto$$serializer).tq = typeParametersSerializers;
  protoOf(ExerciseDto$$serializer).tq = typeParametersSerializers;
  //endregion
  //region block: init
  ProblemCode$static_init_state = 1;
  ProblemOut$Companion$instance = new ProblemOut$Companion();
  ChangeOut$Companion$instance = new ChangeOut$Companion();
  WarningOut$Companion$instance = new WarningOut$Companion();
  ValidateOut$static_init_state = 1;
  PlanOut$static_init_state = 1;
  properties_initialized_ProgramJson_kt_82zw1w = 1;
  ProgramDocument$static_init_state = 1;
  ProgramDto$static_init_state = 1;
  ProgramKind$static_init_state = 1;
  ProgramSlotDto$static_init_state = 1;
  TemplateSetDto$static_init_state = 1;
  ExerciseDto$static_init_state = 1;
  Weekday$static_init_state = 1;
  ProgramSetRole$static_init_state = 1;
  ChangeKind$static_init_state = 1;
  WarningCode$static_init_state = 1;
  //endregion
  //region block: exports
  function $jsExportAll$(_) {
    var com = _.com || (_.com = {});
    var example = com.example || (com.example = {});
    var androidapp = example.androidapp || (example.androidapp = {});
    var shared = androidapp.shared || (androidapp.shared = {});
    shared.programFormatVersion = programFormatVersion;
    shared.programMinimumFormatVersion = programMinimumFormatVersion;
    shared.validateJson = validateJson;
    shared.planJson = planJson;
  }
  $jsExportAll$(_);
  //endregion
  return _;
}));

//# sourceMappingURL=workout-shared.js.map
