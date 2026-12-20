(function (factory) {
  if (typeof define === 'function' && define.amd)
    define(['exports', './kotlin-kotlin-stdlib.js', './kotlinx-serialization-kotlinx-serialization-core.js'], factory);
  else if (typeof exports === 'object')
    factory(module.exports, require('./kotlin-kotlin-stdlib.js'), require('./kotlinx-serialization-kotlinx-serialization-core.js'));
  else {
    if (typeof globalThis['kotlin-kotlin-stdlib'] === 'undefined') {
      throw new Error("Error loading module 'kotlinx-serialization-kotlinx-serialization-json'. Its dependency 'kotlin-kotlin-stdlib' was not found. Please, check whether 'kotlin-kotlin-stdlib' is loaded prior to 'kotlinx-serialization-kotlinx-serialization-json'.");
    }
    if (typeof globalThis['kotlinx-serialization-kotlinx-serialization-core'] === 'undefined') {
      throw new Error("Error loading module 'kotlinx-serialization-kotlinx-serialization-json'. Its dependency 'kotlinx-serialization-kotlinx-serialization-core' was not found. Please, check whether 'kotlinx-serialization-kotlinx-serialization-core' is loaded prior to 'kotlinx-serialization-kotlinx-serialization-json'.");
    }
    globalThis['kotlinx-serialization-kotlinx-serialization-json'] = factory(typeof globalThis['kotlinx-serialization-kotlinx-serialization-json'] === 'undefined' ? {} : globalThis['kotlinx-serialization-kotlinx-serialization-json'], globalThis['kotlin-kotlin-stdlib'], globalThis['kotlinx-serialization-kotlinx-serialization-core']);
  }
}(function (_, kotlin_kotlin, kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core) {
  'use strict';
  //region block: imports
  var imul = Math.imul;
  var Unit$instance = kotlin_kotlin.$_$.n2;
  var staticInitializationFailureWithClassName = kotlin_kotlin.$_$.d8;
  var staticInitializationFailure = kotlin_kotlin.$_$.a6;
  var EmptySerializersModule = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.c2;
  var protoOf = kotlin_kotlin.$_$.c8;
  var initMetadataForObject = kotlin_kotlin.$_$.n7;
  var VOID = kotlin_kotlin.$_$.b;
  var initMetadataForClass = kotlin_kotlin.$_$.i7;
  var toString = kotlin_kotlin.$_$.f8;
  var IllegalArgumentException$IllegalArgumentException_init_$Create$ = kotlin_kotlin.$_$.i3;
  var charSequenceLength = kotlin_kotlin.$_$.z6;
  var charSequenceGet = kotlin_kotlin.$_$.y6;
  var Char$__init__impl__fq95zl = kotlin_kotlin.$_$.d;
  var equals = kotlin_kotlin.$_$.d7;
  var toString_0 = kotlin_kotlin.$_$.za;
  var Enum = kotlin_kotlin.$_$.x9;
  var Decoder = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.n1;
  var CompositeDecoder = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.l1;
  var initMetadataForInterface = kotlin_kotlin.$_$.l7;
  var initMetadataForCompanion = kotlin_kotlin.$_$.j7;
  var hashCode = kotlin_kotlin.$_$.h7;
  var StringBuilder$StringBuilder_init_$Create$ = kotlin_kotlin.$_$.d3;
  var ensureNotNull = kotlin_kotlin.$_$.ra;
  var THROW_CCE = kotlin_kotlin.$_$.da;
  var KtMap = kotlin_kotlin.$_$.u3;
  var numberRangeToNumber = kotlin_kotlin.$_$.z7;
  var ClosedRange = kotlin_kotlin.$_$.g8;
  var isInterface = kotlin_kotlin.$_$.v7;
  var contains = kotlin_kotlin.$_$.j8;
  var convertToInt = kotlin_kotlin.$_$.g6;
  var SerializerFactory = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.x1;
  var getKClassFromExpression = kotlin_kotlin.$_$.n8;
  var getBooleanHashCode = kotlin_kotlin.$_$.e7;
  var getStringHashCode = kotlin_kotlin.$_$.g7;
  var KtList = kotlin_kotlin.$_$.s3;
  var toDouble = kotlin_kotlin.$_$.g9;
  var StringCompanionObject$instance = kotlin_kotlin.$_$.b2;
  var serializer = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.u;
  var InlinePrimitiveDescriptor = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.u1;
  var SerializableWith = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.i2;
  var PolymorphicKind$SEALED$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.a;
  var buildSerialDescriptor = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.h1;
  var noWhenBranchMatchedException = kotlin_kotlin.$_$.xa;
  var KSerializer = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.g2;
  var PrimitiveKind$STRING$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.b;
  var MapSerializer = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.s;
  var SerialDescriptor = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.f1;
  var ListSerializer = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.r;
  var SerialKind$ENUM$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.d;
  var PrimitiveSerialDescriptor = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.b1;
  var toLongOrNull = kotlin_kotlin.$_$.j9;
  var toULongOrNull = kotlin_kotlin.$_$.m9;
  var ULong = kotlin_kotlin.$_$.ka;
  var ULong$Companion$getInstance = kotlin_kotlin.$_$.l2;
  var serializer_0 = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.y;
  var ULong$__get_data__impl__cmi1vp = kotlin_kotlin.$_$.d1;
  var toDoubleOrNull = kotlin_kotlin.$_$.f9;
  var toBooleanStrictOrNull = kotlin_kotlin.$_$.e9;
  var IllegalStateException$IllegalStateException_init_$Create$ = kotlin_kotlin.$_$.k3;
  var KProperty1 = kotlin_kotlin.$_$.q8;
  var getPropertyCallableRef = kotlin_kotlin.$_$.f7;
  var constructCallableReference = kotlin_kotlin.$_$.b7;
  var lazy = kotlin_kotlin.$_$.wa;
  var get_isNullable = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.e1;
  var get_isInline = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.d1;
  var get_annotations = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.c1;
  var Encoder = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.o1;
  var CompositeEncoder = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.m1;
  var captureStack = kotlin_kotlin.$_$.v6;
  var SerializationException = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.j2;
  var SerializationException$SerializationException_init_$Init$ = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.o;
  var defineProp = kotlin_kotlin.$_$.c7;
  var fromInt = kotlin_kotlin.$_$.j6;
  var UInt$__init__impl__unqkj9 = kotlin_kotlin.$_$.t;
  var UInt$toString_impl_7thbfb = kotlin_kotlin.$_$.v;
  var ULong$__init__impl__fjierw = kotlin_kotlin.$_$.c1;
  var ULong$toString_impl_7aquc2 = kotlin_kotlin.$_$.e1;
  var UByte$__init__impl__jlrdug = kotlin_kotlin.$_$.k;
  var UByte$toString_impl_38hv9i = kotlin_kotlin.$_$.m;
  var UShort$__init__impl__7pn4oy = kotlin_kotlin.$_$.l1;
  var UShort$toString_impl_f4m4f0 = kotlin_kotlin.$_$.n1;
  var ElementMarker = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.r1;
  var charSequenceSubSequence = kotlin_kotlin.$_$.a7;
  var coerceAtLeast = kotlin_kotlin.$_$.h8;
  var coerceAtMost = kotlin_kotlin.$_$.i8;
  var isBlank = kotlin_kotlin.$_$.w8;
  var StringBuilder$StringBuilder_init_$Create$_0 = kotlin_kotlin.$_$.e3;
  var Collection = kotlin_kotlin.$_$.n3;
  var SerializationException$SerializationException_init_$Create$ = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.p;
  var toSet = kotlin_kotlin.$_$.u5;
  var jsonCachedSerialNames = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.z1;
  var StructureKind$CLASS$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.e;
  var LinkedHashMap$LinkedHashMap_init_$Create$ = kotlin_kotlin.$_$.y2;
  var ArrayList$ArrayList_init_$Create$ = kotlin_kotlin.$_$.p2;
  var singleOrNull = kotlin_kotlin.$_$.m5;
  var emptyMap = kotlin_kotlin.$_$.v4;
  var LinkedHashSet$LinkedHashSet_init_$Create$ = kotlin_kotlin.$_$.b3;
  var getValue = kotlin_kotlin.$_$.x4;
  var copyOf = kotlin_kotlin.$_$.p4;
  var arrayCopy = kotlin_kotlin.$_$.b4;
  var StructureKind$LIST$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.f;
  var SerialKind$CONTEXTUAL$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.c;
  var PolymorphicKind = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.z;
  var PrimitiveKind = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.a1;
  var StructureKind$MAP$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.g;
  var SerialKind$ENUM = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.g1;
  var contextual = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.d2;
  var SerializersModuleCollector = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.e2;
  var DeepRecursiveFunction = kotlin_kotlin.$_$.v9;
  var invoke = kotlin_kotlin.$_$.sa;
  var CoroutineImpl = kotlin_kotlin.$_$.y5;
  var DeepRecursiveScope = kotlin_kotlin.$_$.w9;
  var Unit = kotlin_kotlin.$_$.na;
  var get_COROUTINE_SUSPENDED = kotlin_kotlin.$_$.x5;
  var initMetadataForLambda = kotlin_kotlin.$_$.m7;
  var initMetadataForCoroutine = kotlin_kotlin.$_$.k7;
  var enumEntries = kotlin_kotlin.$_$.z5;
  var getContextualDescriptor = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.i1;
  var AbstractDecoder$static_init = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.m;
  var AbstractDecoder = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.j1;
  var AbstractPolymorphicSerializer = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.p1;
  var DeserializationStrategy = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.f2;
  var getKClass = kotlin_kotlin.$_$.o8;
  var findPolymorphicSerializer = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.l2;
  var substringBefore = kotlin_kotlin.$_$.c9;
  var removeSuffix = kotlin_kotlin.$_$.y8;
  var substringAfter = kotlin_kotlin.$_$.b9;
  var contains_0 = kotlin_kotlin.$_$.s8;
  var plus = kotlin_kotlin.$_$.ya;
  var missingFieldExceptionWithNewMessage = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.a2;
  var MissingFieldException = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.h2;
  var convertToByte = kotlin_kotlin.$_$.f6;
  var equalsLong = kotlin_kotlin.$_$.i6;
  var convertToShort = kotlin_kotlin.$_$.h6;
  var IllegalArgumentException = kotlin_kotlin.$_$.z9;
  var isFinite = kotlin_kotlin.$_$.ua;
  var isFinite_0 = kotlin_kotlin.$_$.ta;
  var charCodeAt = kotlin_kotlin.$_$.x6;
  var toUInt = kotlin_kotlin.$_$.l9;
  var UInt$__get_data__impl__yvdep0 = kotlin_kotlin.$_$.u;
  var toULong = kotlin_kotlin.$_$.n9;
  var toUByte = kotlin_kotlin.$_$.k9;
  var UByte$__get_data__impl__8eji49 = kotlin_kotlin.$_$.l;
  var toUShort = kotlin_kotlin.$_$.o9;
  var UShort$__get_data__impl__lsr6bz = kotlin_kotlin.$_$.m1;
  var objectCreate = kotlin_kotlin.$_$.b8;
  var AbstractEncoder = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.k1;
  var StructureKind$OBJECT$getInstance = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.h;
  var findPolymorphicSerializer_0 = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.m2;
  var SerializationStrategy = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.k2;
  var toString_1 = kotlin_kotlin.$_$.g;
  var UInt$Companion$getInstance = kotlin_kotlin.$_$.k2;
  var serializer_1 = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.w;
  var UByte$Companion$getInstance = kotlin_kotlin.$_$.j2;
  var serializer_2 = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.x;
  var UShort$Companion$getInstance = kotlin_kotlin.$_$.m2;
  var serializer_3 = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.v;
  var setOf = kotlin_kotlin.$_$.l5;
  var Char$toInt_impl_972ymf = kotlin_kotlin.$_$.f;
  var numberToChar = kotlin_kotlin.$_$.a8;
  var equals_0 = kotlin_kotlin.$_$.t8;
  var toByte = kotlin_kotlin.$_$.e8;
  var NamedValueDecoder$static_init = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.n;
  var startsWith = kotlin_kotlin.$_$.a9;
  var NamedValueDecoder = kotlin_org_jetbrains_kotlinx_kotlinx_serialization_core.$_$.v1;
  var single = kotlin_kotlin.$_$.z8;
  var Char = kotlin_kotlin.$_$.t9;
  var toInt = kotlin_kotlin.$_$.i9;
  var toList = kotlin_kotlin.$_$.q5;
  var toNumber = kotlin_kotlin.$_$.r6;
  var last = kotlin_kotlin.$_$.f5;
  var removeLast = kotlin_kotlin.$_$.k5;
  var lastIndexOf = kotlin_kotlin.$_$.x8;
  var Long = kotlin_kotlin.$_$.aa;
  var Char$minus_impl_uffpsb = kotlin_kotlin.$_$.e;
  var multiply = kotlin_kotlin.$_$.m6;
  var add = kotlin_kotlin.$_$.c6;
  var subtract = kotlin_kotlin.$_$.q6;
  var compare = kotlin_kotlin.$_$.e6;
  var numberToLong = kotlin_kotlin.$_$.o6;
  var negate = kotlin_kotlin.$_$.n6;
  var charArray = kotlin_kotlin.$_$.w6;
  var indexOf = kotlin_kotlin.$_$.u8;
  var indexOf_0 = kotlin_kotlin.$_$.v8;
  var substring = kotlin_kotlin.$_$.d9;
  var HashMap$HashMap_init_$Create$ = kotlin_kotlin.$_$.r2;
  //endregion
  //region block: pre-declaration
  initMetadataForClass(Json, 'Json');
  initMetadataForObject(Json$Default, 'Default', VOID, Json);
  initMetadataForClass(JsonBuilder, 'JsonBuilder');
  initMetadataForClass(JsonImpl, 'JsonImpl', VOID, Json);
  initMetadataForClass(JsonClassDiscriminator, 'JsonClassDiscriminator');
  initMetadataForClass(JsonIgnoreUnknownKeys, 'JsonIgnoreUnknownKeys');
  initMetadataForClass(JsonNames, 'JsonNames');
  initMetadataForClass(JsonConfiguration, 'JsonConfiguration');
  initMetadataForClass(ClassDiscriminatorMode, 'ClassDiscriminatorMode', VOID, Enum);
  initMetadataForInterface(JsonDecoder, 'JsonDecoder', VOID, VOID, [Decoder, CompositeDecoder]);
  initMetadataForCompanion(JsonElement$Companion);
  initMetadataForClass(JsonElement, 'JsonElement', VOID, VOID, VOID, VOID, VOID, {0: JsonElementSerializer$getInstance});
  initMetadataForCompanion(JsonPrimitive$Companion);
  initMetadataForClass(JsonPrimitive, 'JsonPrimitive', VOID, JsonElement, VOID, VOID, VOID, {0: JsonPrimitiveSerializer$getInstance});
  initMetadataForCompanion(JsonObject$Companion);
  initMetadataForClass(JsonObject, 'JsonObject', VOID, JsonElement, [KtMap], VOID, VOID, {0: JsonObjectSerializer$getInstance});
  initMetadataForObject(JsonNull, 'JsonNull', VOID, JsonPrimitive, [SerializerFactory], VOID, VOID, {0: JsonNullSerializer$getInstance});
  initMetadataForClass(JsonLiteral, 'JsonLiteral', VOID, JsonPrimitive);
  initMetadataForCompanion(JsonArray$Companion);
  initMetadataForClass(JsonArray, 'JsonArray', VOID, JsonElement, [KtList], VOID, VOID, {0: JsonArraySerializer$getInstance});
  initMetadataForObject(JsonElementSerializer, 'JsonElementSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(JsonPrimitiveSerializer, 'JsonPrimitiveSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(JsonObjectSerializer$JsonObjectDescriptor, 'JsonObjectDescriptor', VOID, VOID, [SerialDescriptor]);
  initMetadataForObject(JsonObjectSerializer, 'JsonObjectSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(JsonArraySerializer$JsonArrayDescriptor, 'JsonArrayDescriptor', VOID, VOID, [SerialDescriptor]);
  initMetadataForObject(JsonArraySerializer, 'JsonArraySerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(JsonNullSerializer, 'JsonNullSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(JsonLiteralSerializer, 'JsonLiteralSerializer', VOID, VOID, [KSerializer]);
  initMetadataForClass(defer$1, VOID, VOID, VOID, [SerialDescriptor]);
  initMetadataForInterface(JsonEncoder, 'JsonEncoder', VOID, VOID, [Encoder, CompositeEncoder]);
  initMetadataForClass(JsonException, 'JsonException', VOID, SerializationException);
  initMetadataForClass(JsonDecodingException, 'JsonDecodingException', VOID, JsonException);
  initMetadataForClass(JsonEncodingException, 'JsonEncodingException', VOID, JsonException);
  initMetadataForClass(Composer, 'Composer');
  initMetadataForClass(ComposerForUnsignedNumbers, 'ComposerForUnsignedNumbers', VOID, Composer);
  initMetadataForClass(ComposerForUnquotedLiterals, 'ComposerForUnquotedLiterals', VOID, Composer);
  initMetadataForClass(ComposerWithPrettyPrint, 'ComposerWithPrettyPrint', VOID, Composer);
  initMetadataForClass(JsonElementMarker, 'JsonElementMarker');
  initMetadataForObject(JsonPath$Tombstone, 'Tombstone');
  initMetadataForObject(JsonPath$RedactedKey, 'RedactedKey');
  initMetadataForClass(JsonPath, 'JsonPath');
  initMetadataForClass(JsonSerializersModuleValidator, 'JsonSerializersModuleValidator', VOID, VOID, [SerializersModuleCollector]);
  initMetadataForLambda(JsonTreeReader$JsonTreeReader$readDeepRecursive$slambda, CoroutineImpl, VOID, [2]);
  initMetadataForCoroutine(JsonTreeReader$$readObjectCOROUTINE$, CoroutineImpl);
  initMetadataForClass(JsonTreeReader, 'JsonTreeReader', VOID, VOID, VOID, [1]);
  initMetadataForClass(LexerMode, 'LexerMode', VOID, Enum);
  initMetadataForInterface(PolymorphicJsonDecoder, 'PolymorphicJsonDecoder', VOID, VOID, [JsonDecoder]);
  initMetadataForClass(DescriptorSchemaCache$Key, 'Key', DescriptorSchemaCache$Key);
  initMetadataForClass(DescriptorSchemaCache, 'DescriptorSchemaCache', DescriptorSchemaCache);
  initMetadataForClass(StreamingJsonDecoder$DiscriminatorHolder, 'DiscriminatorHolder');
  initMetadataForClass(StreamingJsonDecoder, 'StreamingJsonDecoder', VOID, AbstractDecoder, [PolymorphicJsonDecoder]);
  initMetadataForClass(JsonDecoderForUnsignedTypes, 'JsonDecoderForUnsignedTypes', VOID, AbstractDecoder);
  initMetadataForClass(StreamingJsonEncoder, 'StreamingJsonEncoder', VOID, AbstractEncoder, [JsonEncoder]);
  initMetadataForClass(AbstractJsonTreeDecoder, 'AbstractJsonTreeDecoder', VOID, NamedValueDecoder, [PolymorphicJsonDecoder]);
  initMetadataForClass(JsonTreeDecoder, 'JsonTreeDecoder', VOID, AbstractJsonTreeDecoder);
  initMetadataForClass(JsonTreeListDecoder, 'JsonTreeListDecoder', VOID, AbstractJsonTreeDecoder);
  initMetadataForClass(JsonPrimitiveDecoder, 'JsonPrimitiveDecoder', VOID, AbstractJsonTreeDecoder);
  initMetadataForClass(JsonTreeMapDecoder, 'JsonTreeMapDecoder', VOID, JsonTreeDecoder);
  initMetadataForClass(AbstractJsonLexer, 'AbstractJsonLexer');
  initMetadataForObject(CharMappings, 'CharMappings');
  initMetadataForClass(StringJsonLexer, 'StringJsonLexer', VOID, AbstractJsonLexer);
  initMetadataForClass(StringJsonLexerWithComments, 'StringJsonLexerWithComments', VOID, StringJsonLexer);
  initMetadataForClass(StringJsonWriter, 'StringJsonWriter', StringJsonWriter);
  //endregion
  var Json$Default$instance;
  function Json$Default$getInstance() {
    Json$static_init();
    return Json$Default$instance;
  }
  var Json$static_init_state;
  function Json$static_init() {
    var state = Json$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(Json);
    }
    Json$static_init_state = 0;
    try {
      if (Json$Default$instance == null)
        new Json$Default();
    } catch ($p) {
      var reason = $p;
      Json$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function Json$Default() {
    Json$Default$instance = this;
    Json.call(this, new JsonConfiguration(), EmptySerializersModule());
  }
  function Json(configuration, serializersModule) {
    Json$Default$getInstance();
    Json$static_init();
    this.mz_1 = configuration;
    this.nz_1 = serializersModule;
    this.oz_1 = new DescriptorSchemaCache();
  }
  protoOf(Json).jj = function () {
    return this.nz_1;
  };
  protoOf(Json).pz = function (serializer, value) {
    var result = new StringJsonWriter();
    try {
      encodeByWriter(this, result, serializer, value);
      return result.toString();
    }finally {
      result.uz();
    }
  };
  protoOf(Json).qz = function (deserializer, string) {
    var lexer = StringJsonLexer_0(this, string);
    var input = new StreamingJsonDecoder(this, LexerMode$OBJ$getInstance(), lexer, deserializer.sf(), null);
    var result = input.ti(deserializer);
    lexer.i10();
    return result;
  };
  protoOf(Json).rz = function (deserializer, element) {
    return readJson(this, element, deserializer);
  };
  protoOf(Json).sz = function (string) {
    return this.qz(JsonElementSerializer$getInstance(), string);
  };
  function Json_0(from, builderAction) {
    from = from === VOID ? Json$Default$getInstance() : from;
    var builder = new JsonBuilder(from);
    builderAction(builder);
    var conf = builder.d11();
    return new JsonImpl(conf, builder.a11_1);
  }
  function JsonBuilder(json) {
    this.j10_1 = json.mz_1.e11_1;
    this.k10_1 = json.mz_1.j11_1;
    this.l10_1 = json.mz_1.f11_1;
    this.m10_1 = json.mz_1.g11_1;
    this.n10_1 = json.mz_1.i11_1;
    this.o10_1 = json.mz_1.k11_1;
    this.p10_1 = json.mz_1.l11_1;
    this.q10_1 = json.mz_1.n11_1;
    this.r10_1 = json.mz_1.u11_1;
    this.s10_1 = json.mz_1.p11_1;
    this.t10_1 = json.mz_1.q11_1;
    this.u10_1 = json.mz_1.r11_1;
    this.v10_1 = json.mz_1.s11_1;
    this.w10_1 = json.mz_1.t11_1;
    this.x10_1 = json.mz_1.o11_1;
    this.y10_1 = json.mz_1.h11_1;
    this.z10_1 = json.mz_1.m11_1;
    this.a11_1 = json.jj();
    this.b11_1 = json.mz_1.v11_1;
    this.c11_1 = json.mz_1.w11_1;
  }
  protoOf(JsonBuilder).d11 = function () {
    if (this.z10_1) {
      // Inline function 'kotlin.require' call
      if (!(this.q10_1 === 'type')) {
        var message = 'Class discriminator should not be specified when array polymorphism is specified';
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
      }
      // Inline function 'kotlin.require' call
      if (!this.r10_1.equals(ClassDiscriminatorMode$POLYMORPHIC$getInstance())) {
        var message_0 = 'useArrayPolymorphism option can only be used if classDiscriminatorMode in a default POLYMORPHIC state.';
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message_0));
      }
    }
    if (!this.n10_1) {
      // Inline function 'kotlin.require' call
      if (!(this.o10_1 === '    ')) {
        var message_1 = 'Indent should not be specified when default printing mode is used';
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message_1));
      }
    } else if (!(this.o10_1 === '    ')) {
      var tmp0 = this.o10_1;
      var tmp$ret$6;
      $l$block: {
        // Inline function 'kotlin.text.all' call
        var inductionVariable = 0;
        while (inductionVariable < charSequenceLength(tmp0)) {
          var element = charSequenceGet(tmp0, inductionVariable);
          inductionVariable = inductionVariable + 1 | 0;
          if (!(element === Char$__init__impl__fq95zl(32) || element === Char$__init__impl__fq95zl(9) || element === Char$__init__impl__fq95zl(13) || element === Char$__init__impl__fq95zl(10))) {
            tmp$ret$6 = false;
            break $l$block;
          }
        }
        tmp$ret$6 = true;
      }
      var allWhitespaces = tmp$ret$6;
      // Inline function 'kotlin.require' call
      if (!allWhitespaces) {
        var message_2 = 'Only whitespace, tab, newline and carriage return are allowed as pretty print symbols. Had ' + this.o10_1;
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message_2));
      }
    }
    return new JsonConfiguration(this.j10_1, this.l10_1, this.m10_1, this.y10_1, this.n10_1, this.k10_1, this.o10_1, this.p10_1, this.z10_1, this.q10_1, this.x10_1, this.s10_1, this.t10_1, this.u10_1, this.v10_1, this.w10_1, this.r10_1, this.b11_1, this.c11_1);
  };
  var JsonImpl$static_init_state;
  function JsonImpl$static_init() {
    var state = JsonImpl$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(JsonImpl);
    }
    JsonImpl$static_init_state = 0;
    try {
      Json$static_init();
    } catch ($p) {
      var reason = $p;
      JsonImpl$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function JsonImpl$validateConfiguration($this) {
    if (equals($this.jj(), EmptySerializersModule()))
      return Unit$instance;
    var collector = new JsonSerializersModuleValidator($this.mz_1);
    $this.jj().uy(collector);
  }
  function JsonImpl(configuration, module_0) {
    JsonImpl$static_init();
    Json.call(this, configuration, module_0);
    JsonImpl$validateConfiguration(this);
  }
  function JsonClassDiscriminator() {
  }
  function JsonIgnoreUnknownKeys() {
  }
  function JsonNames() {
  }
  function JsonConfiguration(encodeDefaults, ignoreUnknownKeys, isLenient, allowStructuredMapKeys, prettyPrint, explicitNulls, prettyPrintIndent, coerceInputValues, useArrayPolymorphism, classDiscriminator, allowSpecialFloatingPointValues, useAlternativeNames, namingStrategy, decodeEnumsCaseInsensitive, allowTrailingComma, allowComments, classDiscriminatorMode, exceptionsWithDebugInfo, maxNestingDepth) {
    encodeDefaults = encodeDefaults === VOID ? false : encodeDefaults;
    ignoreUnknownKeys = ignoreUnknownKeys === VOID ? false : ignoreUnknownKeys;
    isLenient = isLenient === VOID ? false : isLenient;
    allowStructuredMapKeys = allowStructuredMapKeys === VOID ? false : allowStructuredMapKeys;
    prettyPrint = prettyPrint === VOID ? false : prettyPrint;
    explicitNulls = explicitNulls === VOID ? true : explicitNulls;
    prettyPrintIndent = prettyPrintIndent === VOID ? '    ' : prettyPrintIndent;
    coerceInputValues = coerceInputValues === VOID ? false : coerceInputValues;
    useArrayPolymorphism = useArrayPolymorphism === VOID ? false : useArrayPolymorphism;
    classDiscriminator = classDiscriminator === VOID ? 'type' : classDiscriminator;
    allowSpecialFloatingPointValues = allowSpecialFloatingPointValues === VOID ? false : allowSpecialFloatingPointValues;
    useAlternativeNames = useAlternativeNames === VOID ? true : useAlternativeNames;
    namingStrategy = namingStrategy === VOID ? null : namingStrategy;
    decodeEnumsCaseInsensitive = decodeEnumsCaseInsensitive === VOID ? false : decodeEnumsCaseInsensitive;
    allowTrailingComma = allowTrailingComma === VOID ? false : allowTrailingComma;
    allowComments = allowComments === VOID ? false : allowComments;
    classDiscriminatorMode = classDiscriminatorMode === VOID ? ClassDiscriminatorMode$POLYMORPHIC$getInstance() : classDiscriminatorMode;
    exceptionsWithDebugInfo = exceptionsWithDebugInfo === VOID ? true : exceptionsWithDebugInfo;
    maxNestingDepth = maxNestingDepth === VOID ? 400 : maxNestingDepth;
    this.e11_1 = encodeDefaults;
    this.f11_1 = ignoreUnknownKeys;
    this.g11_1 = isLenient;
    this.h11_1 = allowStructuredMapKeys;
    this.i11_1 = prettyPrint;
    this.j11_1 = explicitNulls;
    this.k11_1 = prettyPrintIndent;
    this.l11_1 = coerceInputValues;
    this.m11_1 = useArrayPolymorphism;
    this.n11_1 = classDiscriminator;
    this.o11_1 = allowSpecialFloatingPointValues;
    this.p11_1 = useAlternativeNames;
    this.q11_1 = namingStrategy;
    this.r11_1 = decodeEnumsCaseInsensitive;
    this.s11_1 = allowTrailingComma;
    this.t11_1 = allowComments;
    this.u11_1 = classDiscriminatorMode;
    this.v11_1 = exceptionsWithDebugInfo;
    this.w11_1 = maxNestingDepth;
  }
  protoOf(JsonConfiguration).toString = function () {
    return 'JsonConfiguration(encodeDefaults=' + this.e11_1 + ', ignoreUnknownKeys=' + this.f11_1 + ', isLenient=' + this.g11_1 + ', ' + ('allowStructuredMapKeys=' + this.h11_1 + ', prettyPrint=' + this.i11_1 + ', explicitNulls=' + this.j11_1 + ', ') + ("prettyPrintIndent='" + this.k11_1 + "', coerceInputValues=" + this.l11_1 + ', useArrayPolymorphism=' + this.m11_1 + ', ') + ("classDiscriminator='" + this.n11_1 + "', allowSpecialFloatingPointValues=" + this.o11_1 + ', ') + ('useAlternativeNames=' + this.p11_1 + ', namingStrategy=' + toString_0(this.q11_1) + ', decodeEnumsCaseInsensitive=' + this.r11_1 + ', ') + ('allowTrailingComma=' + this.s11_1 + ', allowComments=' + this.t11_1 + ', classDiscriminatorMode=' + this.u11_1.toString() + ', ') + ('exceptionsWithDebugInfo=' + this.v11_1 + ', maxNestingDepth=' + this.w11_1 + ')');
  };
  var ClassDiscriminatorMode$static_init_state;
  function ClassDiscriminatorMode$static_init() {
    var state = ClassDiscriminatorMode$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ClassDiscriminatorMode);
    }
    ClassDiscriminatorMode$static_init_state = 0;
    try {
      ClassDiscriminatorMode$NONE$instance = new ClassDiscriminatorMode('NONE', 0);
      ClassDiscriminatorMode$ALL_JSON_OBJECTS$instance = new ClassDiscriminatorMode('ALL_JSON_OBJECTS', 1);
      ClassDiscriminatorMode$POLYMORPHIC$instance = new ClassDiscriminatorMode('POLYMORPHIC', 2);
    } catch ($p) {
      var reason = $p;
      ClassDiscriminatorMode$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  var ClassDiscriminatorMode$NONE$instance;
  var ClassDiscriminatorMode$ALL_JSON_OBJECTS$instance;
  var ClassDiscriminatorMode$POLYMORPHIC$instance;
  function ClassDiscriminatorMode$NONE$getInstance() {
    ClassDiscriminatorMode$static_init();
    return ClassDiscriminatorMode$NONE$instance;
  }
  function ClassDiscriminatorMode$ALL_JSON_OBJECTS$getInstance() {
    ClassDiscriminatorMode$static_init();
    return ClassDiscriminatorMode$ALL_JSON_OBJECTS$instance;
  }
  function ClassDiscriminatorMode$POLYMORPHIC$getInstance() {
    ClassDiscriminatorMode$static_init();
    return ClassDiscriminatorMode$POLYMORPHIC$instance;
  }
  function ClassDiscriminatorMode(name, ordinal) {
    Enum.call(this, name, ordinal);
  }
  function JsonDecoder() {
  }
  function get_jsonUnquotedLiteralDescriptor() {
    _init_properties_JsonElement_kt__7cbdc2();
    return jsonUnquotedLiteralDescriptor;
  }
  var jsonUnquotedLiteralDescriptor;
  var JsonElement$Companion$instance;
  function JsonElement$Companion() {
  }
  function JsonElement() {
  }
  var JsonPrimitive$Companion$instance;
  function JsonPrimitive$Companion() {
  }
  function JsonPrimitive() {
    JsonElement.call(this);
  }
  protoOf(JsonPrimitive).toString = function () {
    return this.a12();
  };
  protoOf(JsonPrimitive).z11 = function (builder) {
    builder.q(this.a12());
  };
  var JsonObject$Companion$instance;
  function JsonObject$Companion() {
  }
  function JsonObject(content) {
    JsonElement.call(this);
    this.b12_1 = content;
  }
  protoOf(JsonObject).equals = function (other) {
    return equals(this.b12_1, other);
  };
  protoOf(JsonObject).hashCode = function () {
    return hashCode(this.b12_1);
  };
  protoOf(JsonObject).toString = function () {
    // Inline function 'kotlin.text.buildString' call
    var capacity = imul(this.b12_1.z(), 6);
    // Inline function 'kotlin.apply' call
    var this_0 = StringBuilder$StringBuilder_init_$Create$(capacity);
    this.z11(this_0);
    return this_0.toString();
  };
  protoOf(JsonObject).z11 = function (builder) {
    builder.s(Char$__init__impl__fq95zl(123));
    var first = true;
    // Inline function 'kotlin.collections.iterator' call
    var _iterator__ex2g4s = this.b12_1.g2().t();
    while (_iterator__ex2g4s.u()) {
      var _destruct__k2r9zo = _iterator__ex2g4s.v();
      // Inline function 'kotlin.collections.component1' call
      var key = _destruct__k2r9zo.z1();
      // Inline function 'kotlin.collections.component2' call
      var value = _destruct__k2r9zo.a2();
      if (!first) {
        builder.s(Char$__init__impl__fq95zl(44));
      }
      first = false;
      printQuoted(builder, key);
      builder.s(Char$__init__impl__fq95zl(58));
      value.z11(builder);
    }
    builder.s(Char$__init__impl__fq95zl(125));
  };
  protoOf(JsonObject).r = function () {
    return this.b12_1.r();
  };
  protoOf(JsonObject).c12 = function (key) {
    return this.b12_1.b2(key);
  };
  protoOf(JsonObject).b2 = function (key) {
    if (!(!(key == null) && typeof key === 'string'))
      return false;
    var tmp = ensureNotNull(key);
    return this.c12(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(JsonObject).d12 = function (key) {
    return this.b12_1.d2(key);
  };
  protoOf(JsonObject).d2 = function (key) {
    if (!(!(key == null) && typeof key === 'string'))
      return null;
    var tmp = ensureNotNull(key);
    return this.d12(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(JsonObject).z = function () {
    return this.b12_1.z();
  };
  protoOf(JsonObject).e2 = function () {
    return this.b12_1.e2();
  };
  protoOf(JsonObject).f2 = function () {
    return this.b12_1.f2();
  };
  protoOf(JsonObject).g2 = function () {
    return this.b12_1.g2();
  };
  function get_intOrNull(_this__u8e3s4) {
    _init_properties_JsonElement_kt__7cbdc2();
    // Inline function 'kotlinx.serialization.json.exceptionToNull' call
    var tmp;
    try {
      tmp = parseLongImpl(_this__u8e3s4);
    } catch ($p) {
      var tmp_0;
      if ($p instanceof JsonDecodingException) {
        var e = $p;
        tmp_0 = null;
      } else {
        throw $p;
      }
      tmp = tmp_0;
    }
    var tmp0_elvis_lhs = tmp;
    var tmp_1;
    if (tmp0_elvis_lhs == null) {
      return null;
    } else {
      tmp_1 = tmp0_elvis_lhs;
    }
    var result = tmp_1;
    // Inline function 'kotlin.ranges.contains' call
    var this_0 = numberRangeToNumber(-2147483648, 2147483647);
    if (!contains(isInterface(this_0, ClosedRange) ? this_0 : THROW_CCE(), result))
      return null;
    return convertToInt(result);
  }
  function parseLongImpl(_this__u8e3s4) {
    _init_properties_JsonElement_kt__7cbdc2();
    return StringJsonLexer_0(Json$Default$getInstance(), _this__u8e3s4.a12()).e12();
  }
  function get_jsonPrimitive(_this__u8e3s4) {
    _init_properties_JsonElement_kt__7cbdc2();
    var tmp0_elvis_lhs = _this__u8e3s4 instanceof JsonPrimitive ? _this__u8e3s4 : null;
    var tmp;
    if (tmp0_elvis_lhs == null) {
      error(_this__u8e3s4, 'JsonPrimitive');
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function get_contentOrNull(_this__u8e3s4) {
    _init_properties_JsonElement_kt__7cbdc2();
    var tmp;
    if (_this__u8e3s4 instanceof JsonNull) {
      tmp = null;
    } else {
      tmp = _this__u8e3s4.a12();
    }
    return tmp;
  }
  var JsonNull$instance;
  function JsonNull$getInstance() {
    if (JsonNull$instance == null)
      new JsonNull();
    return JsonNull$instance;
  }
  function JsonNull() {
    JsonNull$instance = this;
    JsonPrimitive.call(this);
    this.f12_1 = 'null';
  }
  protoOf(JsonNull).a12 = function () {
    return this.f12_1;
  };
  protoOf(JsonNull).g12 = function () {
    return JsonNullSerializer$getInstance();
  };
  protoOf(JsonNull).fr = function (typeParamsSerializers) {
    return this.g12();
  };
  function JsonPrimitive_0(value) {
    _init_properties_JsonElement_kt__7cbdc2();
    if (value == null)
      return JsonNull$getInstance();
    return new JsonLiteral(value, true);
  }
  function JsonLiteral(body, isString, coerceToInlineType) {
    coerceToInlineType = coerceToInlineType === VOID ? null : coerceToInlineType;
    JsonPrimitive.call(this);
    this.h12_1 = isString;
    this.i12_1 = coerceToInlineType;
    this.j12_1 = toString(body);
    if (!(this.i12_1 == null)) {
      // Inline function 'kotlin.require' call
      // Inline function 'kotlin.require' call
      if (!this.i12_1.zg()) {
        var message = 'Failed requirement.';
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
      }
    }
  }
  protoOf(JsonLiteral).a12 = function () {
    return this.j12_1;
  };
  protoOf(JsonLiteral).toString = function () {
    var tmp;
    if (this.h12_1) {
      // Inline function 'kotlin.text.buildString' call
      var capacity = this.j12_1.length + 2 | 0;
      // Inline function 'kotlin.apply' call
      var this_0 = StringBuilder$StringBuilder_init_$Create$(capacity);
      printQuoted(this_0, this.j12_1);
      tmp = this_0.toString();
    } else {
      tmp = this.j12_1;
    }
    return tmp;
  };
  protoOf(JsonLiteral).z11 = function (builder) {
    if (this.h12_1) {
      printQuoted(builder, this.j12_1);
    } else {
      builder.q(this.j12_1);
    }
  };
  protoOf(JsonLiteral).equals = function (other) {
    if (this === other)
      return true;
    if (other == null || !getKClassFromExpression(this).equals(getKClassFromExpression(other)))
      return false;
    if (!(other instanceof JsonLiteral))
      THROW_CCE();
    if (!(this.h12_1 === other.h12_1))
      return false;
    if (!(this.j12_1 === other.j12_1))
      return false;
    return true;
  };
  protoOf(JsonLiteral).hashCode = function () {
    var result = getBooleanHashCode(this.h12_1);
    result = imul(31, result) + getStringHashCode(this.j12_1) | 0;
    return result;
  };
  var JsonArray$Companion$instance;
  function JsonArray$Companion() {
  }
  function JsonArray(content) {
    JsonElement.call(this);
    this.k12_1 = content;
  }
  protoOf(JsonArray).equals = function (other) {
    return equals(this.k12_1, other);
  };
  protoOf(JsonArray).hashCode = function () {
    return hashCode(this.k12_1);
  };
  protoOf(JsonArray).toString = function () {
    // Inline function 'kotlin.text.buildString' call
    var capacity = imul(this.k12_1.z() + 1 | 0, 2);
    // Inline function 'kotlin.apply' call
    var this_0 = StringBuilder$StringBuilder_init_$Create$(capacity);
    this.z11(this_0);
    return this_0.toString();
  };
  protoOf(JsonArray).z11 = function (builder) {
    builder.s(Char$__init__impl__fq95zl(91));
    var first = true;
    var _iterator__ex2g4s = this.k12_1.t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      if (!first) {
        builder.s(Char$__init__impl__fq95zl(44));
      }
      first = false;
      element.z11(builder);
    }
    builder.s(Char$__init__impl__fq95zl(93));
  };
  protoOf(JsonArray).r = function () {
    return this.k12_1.r();
  };
  protoOf(JsonArray).t = function () {
    return this.k12_1.t();
  };
  protoOf(JsonArray).a1 = function (index) {
    return this.k12_1.a1(index);
  };
  protoOf(JsonArray).z = function () {
    return this.k12_1.z();
  };
  function get_booleanOrNull(_this__u8e3s4) {
    _init_properties_JsonElement_kt__7cbdc2();
    return toBooleanStrictOrNull_0(_this__u8e3s4.a12());
  }
  function get_float(_this__u8e3s4) {
    _init_properties_JsonElement_kt__7cbdc2();
    // Inline function 'kotlin.text.toFloat' call
    var this_0 = _this__u8e3s4.a12();
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return toDouble(this_0);
  }
  function get_double(_this__u8e3s4) {
    _init_properties_JsonElement_kt__7cbdc2();
    return toDouble(_this__u8e3s4.a12());
  }
  function error(_this__u8e3s4, element) {
    _init_properties_JsonElement_kt__7cbdc2();
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$('Element ' + toString(getKClassFromExpression(_this__u8e3s4)) + ' is not a ' + element);
  }
  var properties_initialized_JsonElement_kt_abxy8s;
  function _init_properties_JsonElement_kt__7cbdc2() {
    var state = properties_initialized_JsonElement_kt_abxy8s;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_JsonElement_kt_abxy8s = 0;
    try {
      jsonUnquotedLiteralDescriptor = InlinePrimitiveDescriptor('kotlinx.serialization.json.JsonUnquotedLiteral', serializer(StringCompanionObject$instance));
    } catch ($p) {
      var reason = $p;
      properties_initialized_JsonElement_kt_abxy8s = 2;
      staticInitializationFailure(reason);
    }
  }
  var JsonElementSerializer$instance;
  function JsonElementSerializer$getInstance() {
    if (JsonElementSerializer$instance == null)
      new JsonElementSerializer();
    return JsonElementSerializer$instance;
  }
  function JsonElementSerializer$JsonElementSerializer$descriptor$lambda($this$buildSerialDescriptor) {
    $this$buildSerialDescriptor.dg('JsonPrimitive', defer(JsonElementSerializer$JsonElementSerializer$descriptor$lambda$lambda));
    $this$buildSerialDescriptor.dg('JsonNull', defer(JsonElementSerializer$JsonElementSerializer$descriptor$lambda$lambda_0));
    $this$buildSerialDescriptor.dg('JsonLiteral', defer(JsonElementSerializer$JsonElementSerializer$descriptor$lambda$lambda_1));
    $this$buildSerialDescriptor.dg('JsonObject', defer(JsonElementSerializer$JsonElementSerializer$descriptor$lambda$lambda_2));
    $this$buildSerialDescriptor.dg('JsonArray', defer(JsonElementSerializer$JsonElementSerializer$descriptor$lambda$lambda_3));
    return Unit$instance;
  }
  function JsonElementSerializer$JsonElementSerializer$descriptor$lambda$lambda() {
    return JsonPrimitiveSerializer$getInstance().l12_1;
  }
  function JsonElementSerializer$JsonElementSerializer$descriptor$lambda$lambda_0() {
    return JsonNullSerializer$getInstance().m12_1;
  }
  function JsonElementSerializer$JsonElementSerializer$descriptor$lambda$lambda_1() {
    return JsonLiteralSerializer$getInstance().n12_1;
  }
  function JsonElementSerializer$JsonElementSerializer$descriptor$lambda$lambda_2() {
    return JsonObjectSerializer$getInstance().o12_1;
  }
  function JsonElementSerializer$JsonElementSerializer$descriptor$lambda$lambda_3() {
    return JsonArraySerializer$getInstance().p12_1;
  }
  function JsonElementSerializer() {
    JsonElementSerializer$instance = this;
    var tmp = PolymorphicKind$SEALED$getInstance();
    this.q12_1 = buildSerialDescriptor('kotlinx.serialization.json.JsonElement', tmp, [], JsonElementSerializer$JsonElementSerializer$descriptor$lambda);
  }
  protoOf(JsonElementSerializer).sf = function () {
    return this.q12_1;
  };
  protoOf(JsonElementSerializer).r12 = function (encoder, value) {
    verify(encoder);
    if (value instanceof JsonPrimitive) {
      encoder.mk(JsonPrimitiveSerializer$getInstance(), value);
    } else {
      if (value instanceof JsonObject) {
        encoder.mk(JsonObjectSerializer$getInstance(), value);
      } else {
        if (value instanceof JsonArray) {
          encoder.mk(JsonArraySerializer$getInstance(), value);
        } else {
          noWhenBranchMatchedException();
        }
      }
    }
  };
  protoOf(JsonElementSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.r12(encoder, tmp instanceof JsonElement ? tmp : THROW_CCE());
  };
  protoOf(JsonElementSerializer).uf = function (decoder) {
    var input = asJsonDecoder(decoder);
    return input.y11();
  };
  var JsonPrimitiveSerializer$instance;
  function JsonPrimitiveSerializer$getInstance() {
    if (JsonPrimitiveSerializer$instance == null)
      new JsonPrimitiveSerializer();
    return JsonPrimitiveSerializer$instance;
  }
  function JsonPrimitiveSerializer() {
    JsonPrimitiveSerializer$instance = this;
    this.l12_1 = buildSerialDescriptor('kotlinx.serialization.json.JsonPrimitive', PrimitiveKind$STRING$getInstance(), []);
  }
  protoOf(JsonPrimitiveSerializer).sf = function () {
    return this.l12_1;
  };
  protoOf(JsonPrimitiveSerializer).s12 = function (encoder, value) {
    verify(encoder);
    var tmp;
    if (value instanceof JsonNull) {
      encoder.mk(JsonNullSerializer$getInstance(), JsonNull$getInstance());
      tmp = Unit$instance;
    } else {
      var tmp_0 = JsonLiteralSerializer$getInstance();
      encoder.mk(tmp_0, value instanceof JsonLiteral ? value : THROW_CCE());
      tmp = Unit$instance;
    }
    return tmp;
  };
  protoOf(JsonPrimitiveSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.s12(encoder, tmp instanceof JsonPrimitive ? tmp : THROW_CCE());
  };
  protoOf(JsonPrimitiveSerializer).uf = function (decoder) {
    var jsonDecoder = asJsonDecoder(decoder);
    var result = jsonDecoder.y11();
    if (!(result instanceof JsonPrimitive)) {
      // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
      var shortMessage = 'Unexpected JSON element, expected JsonPrimitive, had ' + toString(getKClassFromExpression(result));
      var tmp;
      if (jsonDecoder.x11().mz_1.v11_1) {
        var tmp$ret$3 = toString(result);
        tmp = toString(minify(tmp$ret$3));
      } else {
        tmp = null;
      }
      var inputValue = tmp;
      throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, shortMessage, null, null, inputValue), shortMessage, -1, null, inputValue, null);
    }
    return result;
  };
  var JsonObjectSerializer$JsonObjectDescriptor$instance;
  function JsonObjectSerializer$JsonObjectDescriptor$getInstance() {
    if (JsonObjectSerializer$JsonObjectDescriptor$instance == null)
      new JsonObjectSerializer$JsonObjectDescriptor();
    return JsonObjectSerializer$JsonObjectDescriptor$instance;
  }
  var JsonObjectSerializer$instance;
  function JsonObjectSerializer$getInstance() {
    if (JsonObjectSerializer$instance == null)
      new JsonObjectSerializer();
    return JsonObjectSerializer$instance;
  }
  function JsonObjectSerializer$JsonObjectDescriptor() {
    JsonObjectSerializer$JsonObjectDescriptor$instance = this;
    this.t12_1 = MapSerializer(serializer(StringCompanionObject$instance), JsonElementSerializer$getInstance()).sf();
    this.u12_1 = 'kotlinx.serialization.json.JsonObject';
  }
  protoOf(JsonObjectSerializer$JsonObjectDescriptor).xg = function () {
    return this.u12_1;
  };
  protoOf(JsonObjectSerializer$JsonObjectDescriptor).ch = function (index) {
    return this.t12_1.ch(index);
  };
  protoOf(JsonObjectSerializer$JsonObjectDescriptor).dh = function (name) {
    return this.t12_1.dh(name);
  };
  protoOf(JsonObjectSerializer$JsonObjectDescriptor).eh = function (index) {
    return this.t12_1.eh(index);
  };
  protoOf(JsonObjectSerializer$JsonObjectDescriptor).fh = function (index) {
    return this.t12_1.fh(index);
  };
  protoOf(JsonObjectSerializer$JsonObjectDescriptor).gh = function (index) {
    return this.t12_1.gh(index);
  };
  protoOf(JsonObjectSerializer$JsonObjectDescriptor).yg = function () {
    return this.t12_1.yg();
  };
  protoOf(JsonObjectSerializer$JsonObjectDescriptor).tg = function () {
    return this.t12_1.tg();
  };
  protoOf(JsonObjectSerializer$JsonObjectDescriptor).zg = function () {
    return this.t12_1.zg();
  };
  protoOf(JsonObjectSerializer$JsonObjectDescriptor).ah = function () {
    return this.t12_1.ah();
  };
  protoOf(JsonObjectSerializer$JsonObjectDescriptor).bh = function () {
    return this.t12_1.bh();
  };
  function JsonObjectSerializer() {
    JsonObjectSerializer$instance = this;
    this.o12_1 = JsonObjectSerializer$JsonObjectDescriptor$getInstance();
  }
  protoOf(JsonObjectSerializer).sf = function () {
    return this.o12_1;
  };
  protoOf(JsonObjectSerializer).v12 = function (encoder, value) {
    verify(encoder);
    MapSerializer(serializer(StringCompanionObject$instance), JsonElementSerializer$getInstance()).tf(encoder, value);
  };
  protoOf(JsonObjectSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.v12(encoder, tmp instanceof JsonObject ? tmp : THROW_CCE());
  };
  protoOf(JsonObjectSerializer).uf = function (decoder) {
    verify_0(decoder);
    return new JsonObject(MapSerializer(serializer(StringCompanionObject$instance), JsonElementSerializer$getInstance()).uf(decoder));
  };
  var JsonArraySerializer$JsonArrayDescriptor$instance;
  function JsonArraySerializer$JsonArrayDescriptor$getInstance() {
    if (JsonArraySerializer$JsonArrayDescriptor$instance == null)
      new JsonArraySerializer$JsonArrayDescriptor();
    return JsonArraySerializer$JsonArrayDescriptor$instance;
  }
  var JsonArraySerializer$instance;
  function JsonArraySerializer$getInstance() {
    if (JsonArraySerializer$instance == null)
      new JsonArraySerializer();
    return JsonArraySerializer$instance;
  }
  function JsonArraySerializer$JsonArrayDescriptor() {
    JsonArraySerializer$JsonArrayDescriptor$instance = this;
    this.w12_1 = ListSerializer(JsonElementSerializer$getInstance()).sf();
    this.x12_1 = 'kotlinx.serialization.json.JsonArray';
  }
  protoOf(JsonArraySerializer$JsonArrayDescriptor).xg = function () {
    return this.x12_1;
  };
  protoOf(JsonArraySerializer$JsonArrayDescriptor).ch = function (index) {
    return this.w12_1.ch(index);
  };
  protoOf(JsonArraySerializer$JsonArrayDescriptor).dh = function (name) {
    return this.w12_1.dh(name);
  };
  protoOf(JsonArraySerializer$JsonArrayDescriptor).eh = function (index) {
    return this.w12_1.eh(index);
  };
  protoOf(JsonArraySerializer$JsonArrayDescriptor).fh = function (index) {
    return this.w12_1.fh(index);
  };
  protoOf(JsonArraySerializer$JsonArrayDescriptor).gh = function (index) {
    return this.w12_1.gh(index);
  };
  protoOf(JsonArraySerializer$JsonArrayDescriptor).yg = function () {
    return this.w12_1.yg();
  };
  protoOf(JsonArraySerializer$JsonArrayDescriptor).tg = function () {
    return this.w12_1.tg();
  };
  protoOf(JsonArraySerializer$JsonArrayDescriptor).zg = function () {
    return this.w12_1.zg();
  };
  protoOf(JsonArraySerializer$JsonArrayDescriptor).ah = function () {
    return this.w12_1.ah();
  };
  protoOf(JsonArraySerializer$JsonArrayDescriptor).bh = function () {
    return this.w12_1.bh();
  };
  function JsonArraySerializer() {
    JsonArraySerializer$instance = this;
    this.p12_1 = JsonArraySerializer$JsonArrayDescriptor$getInstance();
  }
  protoOf(JsonArraySerializer).sf = function () {
    return this.p12_1;
  };
  protoOf(JsonArraySerializer).y12 = function (encoder, value) {
    verify(encoder);
    ListSerializer(JsonElementSerializer$getInstance()).tf(encoder, value);
  };
  protoOf(JsonArraySerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.y12(encoder, tmp instanceof JsonArray ? tmp : THROW_CCE());
  };
  protoOf(JsonArraySerializer).uf = function (decoder) {
    verify_0(decoder);
    return new JsonArray(ListSerializer(JsonElementSerializer$getInstance()).uf(decoder));
  };
  function defer(deferred) {
    return new defer$1(deferred);
  }
  var JsonNullSerializer$instance;
  function JsonNullSerializer$getInstance() {
    if (JsonNullSerializer$instance == null)
      new JsonNullSerializer();
    return JsonNullSerializer$instance;
  }
  function JsonNullSerializer() {
    JsonNullSerializer$instance = this;
    this.m12_1 = buildSerialDescriptor('kotlinx.serialization.json.JsonNull', SerialKind$ENUM$getInstance(), []);
  }
  protoOf(JsonNullSerializer).sf = function () {
    return this.m12_1;
  };
  protoOf(JsonNullSerializer).z12 = function (encoder, value) {
    verify(encoder);
    encoder.pj();
  };
  protoOf(JsonNullSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.z12(encoder, tmp instanceof JsonNull ? tmp : THROW_CCE());
  };
  protoOf(JsonNullSerializer).uf = function (decoder) {
    verify_0(decoder);
    if (decoder.fi()) {
      throw decodingExceptionOf("Expected 'null' literal");
    }
    decoder.gi();
    return JsonNull$getInstance();
  };
  var JsonLiteralSerializer$instance;
  function JsonLiteralSerializer$getInstance() {
    if (JsonLiteralSerializer$instance == null)
      new JsonLiteralSerializer();
    return JsonLiteralSerializer$instance;
  }
  function JsonLiteralSerializer() {
    JsonLiteralSerializer$instance = this;
    this.n12_1 = PrimitiveSerialDescriptor('kotlinx.serialization.json.JsonLiteral', PrimitiveKind$STRING$getInstance());
  }
  protoOf(JsonLiteralSerializer).sf = function () {
    return this.n12_1;
  };
  protoOf(JsonLiteralSerializer).a13 = function (encoder, value) {
    verify(encoder);
    if (value.h12_1) {
      return encoder.yj(value.j12_1);
    }
    if (!(value.i12_1 == null)) {
      return encoder.ak(value.i12_1).yj(value.j12_1);
    }
    var tmp0_safe_receiver = toLongOrNull(value.j12_1);
    if (tmp0_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      return encoder.uj(tmp0_safe_receiver);
    }
    var tmp1_safe_receiver = toULongOrNull(value.j12_1);
    var tmp = tmp1_safe_receiver;
    if ((tmp == null ? null : new ULong(tmp)) == null)
      null;
    else {
      var tmp_0 = tmp1_safe_receiver;
      // Inline function 'kotlin.let' call
      var it = (tmp_0 == null ? null : new ULong(tmp_0)).cf_1;
      var tmp_1 = encoder.ak(serializer_0(ULong$Companion$getInstance()).sf());
      // Inline function 'kotlin.ULong.toLong' call
      var tmp$ret$4 = ULong$__get_data__impl__cmi1vp(it);
      tmp_1.uj(tmp$ret$4);
      return Unit$instance;
    }
    var tmp2_safe_receiver = toDoubleOrNull(value.j12_1);
    if (tmp2_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      return encoder.wj(tmp2_safe_receiver);
    }
    var tmp3_safe_receiver = toBooleanStrictOrNull(value.j12_1);
    if (tmp3_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      return encoder.qj(tmp3_safe_receiver);
    }
    encoder.yj(value.j12_1);
  };
  protoOf(JsonLiteralSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.a13(encoder, tmp instanceof JsonLiteral ? tmp : THROW_CCE());
  };
  protoOf(JsonLiteralSerializer).uf = function (decoder) {
    var jsonDecoder = asJsonDecoder(decoder);
    var result = jsonDecoder.y11();
    if (!(result instanceof JsonLiteral)) {
      // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
      var shortMessage = 'Unexpected JSON element, expected JsonLiteral, had ' + toString(getKClassFromExpression(result));
      var tmp;
      if (jsonDecoder.x11().mz_1.v11_1) {
        var tmp$ret$3 = toString(result);
        tmp = toString(minify(tmp$ret$3));
      } else {
        tmp = null;
      }
      var inputValue = tmp;
      throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, shortMessage, null, null, inputValue), shortMessage, -1, null, inputValue, null);
    }
    return result;
  };
  function verify(encoder) {
    asJsonEncoder(encoder);
  }
  function asJsonDecoder(_this__u8e3s4) {
    var tmp0_elvis_lhs = isInterface(_this__u8e3s4, JsonDecoder) ? _this__u8e3s4 : null;
    var tmp;
    if (tmp0_elvis_lhs == null) {
      throw IllegalStateException$IllegalStateException_init_$Create$('This serializer can be used only with Json format.' + ('Expected Decoder to be JsonDecoder, got ' + toString(getKClassFromExpression(_this__u8e3s4))));
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function verify_0(decoder) {
    asJsonDecoder(decoder);
  }
  function asJsonEncoder(_this__u8e3s4) {
    var tmp0_elvis_lhs = isInterface(_this__u8e3s4, JsonEncoder) ? _this__u8e3s4 : null;
    var tmp;
    if (tmp0_elvis_lhs == null) {
      throw IllegalStateException$IllegalStateException_init_$Create$('This serializer can be used only with Json format.' + ('Expected Encoder to be JsonEncoder, got ' + toString(getKClassFromExpression(_this__u8e3s4))));
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function _no_name_provided_$_get_original__fd135h($this) {
    var tmp0 = $this.b13_1;
    var tmp = KProperty1;
    // Inline function 'kotlin.getValue' call
    getPropertyCallableRef('original', 1, tmp, _no_name_provided_$defer$o$_get_original_$ref_93zap7(), null);
    return tmp0.a2();
  }
  function _no_name_provided_$defer$o$_get_original_$ref_93zap7() {
    return constructCallableReference(function (p0) {
      return _no_name_provided_$_get_original__fd135h(p0);
    }, 1, 0, 8);
  }
  function defer$1($deferred) {
    this.b13_1 = lazy($deferred);
  }
  protoOf(defer$1).xg = function () {
    return _no_name_provided_$_get_original__fd135h(this).xg();
  };
  protoOf(defer$1).yg = function () {
    return _no_name_provided_$_get_original__fd135h(this).yg();
  };
  protoOf(defer$1).ah = function () {
    return _no_name_provided_$_get_original__fd135h(this).ah();
  };
  protoOf(defer$1).ch = function (index) {
    return _no_name_provided_$_get_original__fd135h(this).ch(index);
  };
  protoOf(defer$1).dh = function (name) {
    return _no_name_provided_$_get_original__fd135h(this).dh(name);
  };
  protoOf(defer$1).eh = function (index) {
    return _no_name_provided_$_get_original__fd135h(this).eh(index);
  };
  protoOf(defer$1).fh = function (index) {
    return _no_name_provided_$_get_original__fd135h(this).fh(index);
  };
  protoOf(defer$1).gh = function (index) {
    return _no_name_provided_$_get_original__fd135h(this).gh(index);
  };
  function JsonEncoder() {
  }
  function JsonDecodingException(fullMessage, shortMessage, offset, path, input, hint) {
    JsonException.call(this, fullMessage);
    captureStack(this, JsonDecodingException);
    this.d13_1 = shortMessage;
    this.e13_1 = offset;
    this.f13_1 = path;
    this.g13_1 = input;
    this.h13_1 = hint;
  }
  function JsonEncodingException(shortMessage, classSerialName, hint) {
    classSerialName = classSerialName === VOID ? null : classSerialName;
    hint = hint === VOID ? null : hint;
    JsonException.call(this, formatEncodingException(shortMessage, hint));
    captureStack(this, JsonEncodingException);
    this.k13_1 = shortMessage;
    this.l13_1 = classSerialName;
    this.m13_1 = hint;
  }
  function JsonException(message) {
    SerializationException$SerializationException_init_$Init$(message, this);
    captureStack(this, JsonException);
    this.i13_1 = message;
    delete this.message;
  }
  protoOf(JsonException).e = function () {
    return this.i13_1;
  };
  function Composer(writer) {
    this.n13_1 = writer;
    this.o13_1 = true;
  }
  protoOf(Composer).p13 = function () {
    this.o13_1 = true;
  };
  protoOf(Composer).q13 = function () {
    return Unit$instance;
  };
  protoOf(Composer).r13 = function () {
    this.o13_1 = false;
  };
  protoOf(Composer).s13 = function () {
    this.o13_1 = false;
  };
  protoOf(Composer).t13 = function () {
    return Unit$instance;
  };
  protoOf(Composer).u13 = function (v) {
    return this.n13_1.v13(v);
  };
  protoOf(Composer).w13 = function (v) {
    return this.n13_1.x13(v);
  };
  protoOf(Composer).y13 = function (v) {
    return this.n13_1.x13(v.toString());
  };
  protoOf(Composer).z13 = function (v) {
    return this.n13_1.x13(v.toString());
  };
  protoOf(Composer).a14 = function (v) {
    return this.n13_1.b14(fromInt(v));
  };
  protoOf(Composer).c14 = function (v) {
    return this.n13_1.b14(fromInt(v));
  };
  protoOf(Composer).d14 = function (v) {
    return this.n13_1.b14(fromInt(v));
  };
  protoOf(Composer).e14 = function (v) {
    return this.n13_1.b14(v);
  };
  protoOf(Composer).f14 = function (v) {
    return this.n13_1.x13(v.toString());
  };
  protoOf(Composer).g14 = function (value) {
    return this.n13_1.h14(value);
  };
  function Composer_0(sb, json) {
    return json.mz_1.i11_1 ? new ComposerWithPrettyPrint(sb, json) : new Composer(sb);
  }
  function ComposerForUnsignedNumbers(writer, forceQuoting) {
    Composer.call(this, writer);
    this.k14_1 = forceQuoting;
  }
  protoOf(ComposerForUnsignedNumbers).d14 = function (v) {
    if (this.k14_1) {
      // Inline function 'kotlin.toUInt' call
      var tmp$ret$0 = UInt$__init__impl__unqkj9(v);
      this.g14(UInt$toString_impl_7thbfb(tmp$ret$0));
    } else {
      // Inline function 'kotlin.toUInt' call
      var tmp$ret$1 = UInt$__init__impl__unqkj9(v);
      this.w13(UInt$toString_impl_7thbfb(tmp$ret$1));
    }
  };
  protoOf(ComposerForUnsignedNumbers).e14 = function (v) {
    if (this.k14_1) {
      // Inline function 'kotlin.toULong' call
      var tmp$ret$0 = ULong$__init__impl__fjierw(v);
      this.g14(ULong$toString_impl_7aquc2(tmp$ret$0));
    } else {
      // Inline function 'kotlin.toULong' call
      var tmp$ret$1 = ULong$__init__impl__fjierw(v);
      this.w13(ULong$toString_impl_7aquc2(tmp$ret$1));
    }
  };
  protoOf(ComposerForUnsignedNumbers).a14 = function (v) {
    if (this.k14_1) {
      // Inline function 'kotlin.toUByte' call
      var tmp$ret$0 = UByte$__init__impl__jlrdug(v);
      this.g14(UByte$toString_impl_38hv9i(tmp$ret$0));
    } else {
      // Inline function 'kotlin.toUByte' call
      var tmp$ret$1 = UByte$__init__impl__jlrdug(v);
      this.w13(UByte$toString_impl_38hv9i(tmp$ret$1));
    }
  };
  protoOf(ComposerForUnsignedNumbers).c14 = function (v) {
    if (this.k14_1) {
      // Inline function 'kotlin.toUShort' call
      var tmp$ret$0 = UShort$__init__impl__7pn4oy(v);
      this.g14(UShort$toString_impl_f4m4f0(tmp$ret$0));
    } else {
      // Inline function 'kotlin.toUShort' call
      var tmp$ret$1 = UShort$__init__impl__7pn4oy(v);
      this.w13(UShort$toString_impl_f4m4f0(tmp$ret$1));
    }
  };
  function ComposerForUnquotedLiterals(writer, forceQuoting) {
    Composer.call(this, writer);
    this.n14_1 = forceQuoting;
  }
  protoOf(ComposerForUnquotedLiterals).g14 = function (value) {
    if (this.n14_1) {
      protoOf(Composer).g14.call(this, value);
    } else {
      protoOf(Composer).w13.call(this, value);
    }
  };
  function ComposerWithPrettyPrint(writer, json) {
    Composer.call(this, writer);
    this.q14_1 = json;
    this.r14_1 = 0;
  }
  protoOf(ComposerWithPrettyPrint).p13 = function () {
    this.o13_1 = true;
    this.r14_1 = this.r14_1 + 1 | 0;
  };
  protoOf(ComposerWithPrettyPrint).q13 = function () {
    this.r14_1 = this.r14_1 - 1 | 0;
  };
  protoOf(ComposerWithPrettyPrint).r13 = function () {
    this.o13_1 = false;
    this.w13('\n');
    // Inline function 'kotlin.repeat' call
    var times = this.r14_1;
    var inductionVariable = 0;
    if (inductionVariable < times)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        this.w13(this.q14_1.mz_1.k11_1);
      }
       while (inductionVariable < times);
  };
  protoOf(ComposerWithPrettyPrint).s13 = function () {
    if (this.o13_1)
      this.o13_1 = false;
    else {
      this.r13();
    }
  };
  protoOf(ComposerWithPrettyPrint).t13 = function () {
    this.u13(Char$__init__impl__fq95zl(32));
  };
  function JsonElementMarker$readIfAbsent($this, descriptor, index) {
    $this.t14_1 = (!descriptor.gh(index) && descriptor.fh(index).tg());
    return $this.t14_1;
  }
  function JsonElementMarker$JsonElementMarker$readIfAbsent$ref(p0) {
    return constructCallableReference(function (p0_0, p1) {
      var tmp0 = p0;
      return JsonElementMarker$readIfAbsent(tmp0, p0_0, p1);
    }, 2, 0, 9, 'readIfAbsent', [p0]);
  }
  function JsonElementMarker(descriptor) {
    this.s14_1 = new ElementMarker(descriptor, JsonElementMarker$JsonElementMarker$readIfAbsent$ref(this));
    this.t14_1 = false;
  }
  protoOf(JsonElementMarker).u14 = function (index) {
    this.s14_1.vo(index);
  };
  protoOf(JsonElementMarker).v14 = function () {
    return this.s14_1.wo();
  };
  function minify(_this__u8e3s4, offset) {
    offset = offset === VOID ? -1 : offset;
    if (charSequenceLength(_this__u8e3s4) < 200)
      return _this__u8e3s4;
    if (offset === -1) {
      var start = charSequenceLength(_this__u8e3s4) - 60 | 0;
      if (start <= 0)
        return _this__u8e3s4;
      // Inline function 'kotlin.text.substring' call
      var endIndex = charSequenceLength(_this__u8e3s4);
      return '.....' + toString(charSequenceSubSequence(_this__u8e3s4, start, endIndex));
    }
    var start_0 = offset - 30 | 0;
    var end = offset + 30 | 0;
    var prefix = start_0 <= 0 ? '' : '.....';
    var suffix = end >= charSequenceLength(_this__u8e3s4) ? '' : '.....';
    var tmp2 = coerceAtLeast(start_0, 0);
    // Inline function 'kotlin.text.substring' call
    var endIndex_0 = coerceAtMost(end, charSequenceLength(_this__u8e3s4));
    return prefix + toString(charSequenceSubSequence(_this__u8e3s4, tmp2, endIndex_0)) + suffix;
  }
  function access$formatDecodingException$tJsonExceptionsKt(offset, shortMessage, path, hint, input) {
    return formatDecodingException(offset, shortMessage, path, hint, input);
  }
  function invalidTrailingComma(_this__u8e3s4, entity) {
    entity = entity === VOID ? 'object' : entity;
    _this__u8e3s4.w14('Trailing comma before the end of JSON ' + entity, _this__u8e3s4.e10_1 - 1 | 0, "Trailing commas are non-complaint JSON and not allowed by default. Use 'allowTrailingComma = true' in 'Json {}' builder to support them.");
  }
  function throwInvalidFloatingPointDecoded(_this__u8e3s4, result) {
    _this__u8e3s4.x14(nonFiniteFpMessage(result, null), VOID, "It is possible to deserialize them using 'JsonBuilder.allowSpecialFloatingPointValues = true'");
  }
  function InvalidKeyKindException(keyDescriptor) {
    return new JsonEncodingException("Value of type '" + keyDescriptor.xg() + "' can't be used in JSON as a key in the map. " + ("It should have either primitive or enum kind, but its kind is '" + keyDescriptor.yg().toString() + "'"), keyDescriptor.xg(), "Use 'allowStructuredMapKeys = true' in 'Json {}' builder to convert such maps to [key1, value1, key2, value2,...] arrays.");
  }
  function InvalidFloatingPointEncoded(value, key) {
    key = key === VOID ? null : key;
    return new JsonEncodingException(nonFiniteFpMessage(value, key), VOID, "It is possible to deserialize them using 'JsonBuilder.allowSpecialFloatingPointValues = true'");
  }
  function access$nonFiniteFpMessage$tJsonExceptionsKt(value, key) {
    return nonFiniteFpMessage(value, key);
  }
  function decodingExceptionOf(shortMessage, hint) {
    hint = hint === VOID ? null : hint;
    return new JsonDecodingException(formatDecodingException(-1, shortMessage, null, hint, null), shortMessage, -1, null, null, hint);
  }
  function formatEncodingException(shortMessage, hint) {
    var tmp;
    // Inline function 'kotlin.text.isNullOrBlank' call
    if (hint == null || isBlank(hint)) {
      tmp = '';
    } else {
      tmp = '\n' + hint;
    }
    return shortMessage + tmp;
  }
  function decodingExceptionOf_0(_this__u8e3s4, shortMessage, offset, path, hint, input) {
    // Inline function 'kotlinx.serialization.json.internal.ifDebugInput' call
    var tmp;
    if (_this__u8e3s4.d10_1.v11_1) {
      tmp = toString(minify(input, offset));
    } else {
      tmp = null;
    }
    var inputValue = tmp;
    return new JsonDecodingException(formatDecodingException(offset, shortMessage, path, hint, inputValue), shortMessage, offset, path, inputValue, hint);
  }
  function formatDecodingException(offset, shortMessage, path, hint, input) {
    // Inline function 'kotlin.text.buildString' call
    // Inline function 'kotlin.apply' call
    var this_0 = StringBuilder$StringBuilder_init_$Create$_0();
    if (offset >= 0) {
      this_0.q('Unexpected JSON token at offset ' + offset + ': ');
    }
    this_0.q(shortMessage);
    // Inline function 'kotlin.text.isNullOrBlank' call
    if (!(path == null || isBlank(path))) {
      this_0.q(' at path: ');
      this_0.q(path);
    }
    // Inline function 'kotlin.text.isNullOrBlank' call
    if (!(hint == null || isBlank(hint))) {
      this_0.q('\n' + hint);
    }
    if (!(input == null)) {
      this_0.q('\nJSON input: ');
      this_0.q(input);
    }
    return this_0.toString();
  }
  function nonFiniteFpMessage(value, key) {
    return 'Unexpected special floating-point value ' + toString(value) + (!(key == null) ? ' with key ' + key + '. ' : '. ') + 'By default, ' + 'non-finite floating point values are prohibited because they do not conform JSON specification.';
  }
  function get_JsonDeserializationNamesKey() {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    return JsonDeserializationNamesKey;
  }
  var JsonDeserializationNamesKey;
  function get_JsonSerializationNamesKey() {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    return JsonSerializationNamesKey;
  }
  var JsonSerializationNamesKey;
  function ignoreUnknownKeys(_this__u8e3s4, json) {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    var tmp;
    if (json.mz_1.f11_1) {
      tmp = true;
    } else {
      var tmp0 = _this__u8e3s4.bh();
      var tmp$ret$0;
      $l$block_0: {
        // Inline function 'kotlin.collections.any' call
        var tmp_0;
        if (isInterface(tmp0, Collection)) {
          tmp_0 = tmp0.r();
        } else {
          tmp_0 = false;
        }
        if (tmp_0) {
          tmp$ret$0 = false;
          break $l$block_0;
        }
        var _iterator__ex2g4s = tmp0.t();
        while (_iterator__ex2g4s.u()) {
          var element = _iterator__ex2g4s.v();
          if (element instanceof JsonIgnoreUnknownKeys) {
            tmp$ret$0 = true;
            break $l$block_0;
          }
        }
        tmp$ret$0 = false;
      }
      tmp = tmp$ret$0;
    }
    return tmp;
  }
  function getJsonNameIndex(_this__u8e3s4, json, name) {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    if (decodeCaseInsensitive(json, _this__u8e3s4)) {
      // Inline function 'kotlin.text.lowercase' call
      // Inline function 'kotlin.js.asDynamic' call
      var tmp$ret$0 = name.toLowerCase();
      return getJsonNameIndexSlowPath(_this__u8e3s4, json, tmp$ret$0);
    }
    var strategy = namingStrategy(_this__u8e3s4, json);
    if (!(strategy == null))
      return getJsonNameIndexSlowPath(_this__u8e3s4, json, name);
    var index = _this__u8e3s4.dh(name);
    if (!(index === -3))
      return index;
    if (!json.mz_1.p11_1)
      return index;
    return getJsonNameIndexSlowPath(_this__u8e3s4, json, name);
  }
  function getJsonNameIndexOrThrow(_this__u8e3s4, json, name, suffix) {
    suffix = suffix === VOID ? '' : suffix;
    _init_properties_JsonNamesMap_kt__cbbp0k();
    var index = getJsonNameIndex(_this__u8e3s4, json, name);
    if (index === -3)
      throw SerializationException$SerializationException_init_$Create$(_this__u8e3s4.xg() + " does not contain element with name '" + name + "'" + suffix);
    return index;
  }
  function getJsonElementName(_this__u8e3s4, json, index) {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    var strategy = namingStrategy(_this__u8e3s4, json);
    return strategy == null ? _this__u8e3s4.ch(index) : serializationNamesIndices(_this__u8e3s4, json, strategy)[index];
  }
  function getJsonEncodedNames(_this__u8e3s4, json) {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    var strategy = namingStrategy(_this__u8e3s4, json);
    return strategy == null ? jsonCachedSerialNames(_this__u8e3s4) : toSet(serializationNamesIndices(_this__u8e3s4, json, strategy));
  }
  function decodeCaseInsensitive(_this__u8e3s4, descriptor) {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    return _this__u8e3s4.mz_1.r11_1 && equals(descriptor.yg(), SerialKind$ENUM$getInstance());
  }
  function getJsonNameIndexSlowPath(_this__u8e3s4, json, name) {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    var tmp0_elvis_lhs = deserializationNamesMap(json, _this__u8e3s4).d2(name);
    return tmp0_elvis_lhs == null ? -3 : tmp0_elvis_lhs;
  }
  function namingStrategy(_this__u8e3s4, json) {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    return equals(_this__u8e3s4.yg(), StructureKind$CLASS$getInstance()) ? json.mz_1.q11_1 : null;
  }
  function serializationNamesIndices(_this__u8e3s4, json, strategy) {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    var tmp = get_schemaCache(json);
    var tmp_0 = get_JsonSerializationNamesKey();
    return tmp.z14(_this__u8e3s4, tmp_0, serializationNamesIndices$lambda(_this__u8e3s4, strategy));
  }
  function deserializationNamesMap(_this__u8e3s4, descriptor) {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    var tmp = get_schemaCache(_this__u8e3s4);
    var tmp_0 = get_JsonDeserializationNamesKey();
    return tmp.z14(descriptor, tmp_0, deserializationNamesMap$lambda(descriptor, _this__u8e3s4));
  }
  function buildDeserializationNamesMap(_this__u8e3s4, json) {
    _init_properties_JsonNamesMap_kt__cbbp0k();
    // Inline function 'kotlin.collections.mutableMapOf' call
    var builder = LinkedHashMap$LinkedHashMap_init_$Create$();
    var useLowercaseEnums = decodeCaseInsensitive(json, _this__u8e3s4);
    var strategyForClasses = namingStrategy(_this__u8e3s4, json);
    var inductionVariable = 0;
    var last = _this__u8e3s4.ah();
    if (inductionVariable < last)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        // Inline function 'kotlin.collections.filterIsInstance' call
        var tmp0 = _this__u8e3s4.eh(i);
        // Inline function 'kotlin.collections.filterIsInstanceTo' call
        var destination = ArrayList$ArrayList_init_$Create$();
        var _iterator__ex2g4s = tmp0.t();
        while (_iterator__ex2g4s.u()) {
          var element = _iterator__ex2g4s.v();
          if (element instanceof JsonNames) {
            destination.y(element);
          }
        }
        var tmp0_safe_receiver = singleOrNull(destination);
        var tmp1_safe_receiver = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.a15_1;
        if (tmp1_safe_receiver == null)
          null;
        else {
          // Inline function 'kotlin.collections.forEach' call
          var inductionVariable_0 = 0;
          var last_0 = tmp1_safe_receiver.length;
          while (inductionVariable_0 < last_0) {
            var element_0 = tmp1_safe_receiver[inductionVariable_0];
            inductionVariable_0 = inductionVariable_0 + 1 | 0;
            var tmp;
            if (useLowercaseEnums) {
              // Inline function 'kotlin.text.lowercase' call
              // Inline function 'kotlin.js.asDynamic' call
              tmp = element_0.toLowerCase();
            } else {
              tmp = element_0;
            }
            buildDeserializationNamesMap$putOrThrow(builder, _this__u8e3s4, tmp, i);
          }
        }
        var tmp_0;
        if (useLowercaseEnums) {
          // Inline function 'kotlin.text.lowercase' call
          // Inline function 'kotlin.js.asDynamic' call
          tmp_0 = _this__u8e3s4.ch(i).toLowerCase();
        } else if (!(strategyForClasses == null)) {
          tmp_0 = strategyForClasses.b15(_this__u8e3s4, i, _this__u8e3s4.ch(i));
        } else {
          tmp_0 = null;
        }
        var nameToPut = tmp_0;
        if (nameToPut == null)
          null;
        else {
          // Inline function 'kotlin.let' call
          buildDeserializationNamesMap$putOrThrow(builder, _this__u8e3s4, nameToPut, i);
        }
      }
       while (inductionVariable < last);
    // Inline function 'kotlin.collections.ifEmpty' call
    var tmp_1;
    if (builder.r()) {
      tmp_1 = emptyMap();
    } else {
      tmp_1 = builder;
    }
    return tmp_1;
  }
  function serializationNamesIndices$lambda($this_serializationNamesIndices, $strategy) {
    return function () {
      // Inline function 'kotlin.collections.mutableSetOf' call
      var trackingSet = LinkedHashSet$LinkedHashSet_init_$Create$();
      var tmp = 0;
      var tmp_0 = $this_serializationNamesIndices.ah();
      // Inline function 'kotlin.arrayOfNulls' call
      var tmp_1 = Array(tmp_0);
      while (tmp < tmp_0) {
        var tmp_2 = tmp;
        var baseName = $this_serializationNamesIndices.ch(tmp_2);
        var name = $strategy.b15($this_serializationNamesIndices, tmp_2, baseName);
        if (!trackingSet.y(name))
          throw new JsonEncodingException("The transformed name '" + name + "' for property " + baseName + ' already exists ' + ('in ' + toString($this_serializationNamesIndices)), $this_serializationNamesIndices.xg());
        tmp_1[tmp_2] = name;
        tmp = tmp + 1 | 0;
      }
      return tmp_1;
    };
  }
  function deserializationNamesMap$lambda($descriptor, $this_deserializationNamesMap) {
    return function () {
      return buildDeserializationNamesMap($descriptor, $this_deserializationNamesMap);
    };
  }
  function buildDeserializationNamesMap$putOrThrow(_this__u8e3s4, $this_buildDeserializationNamesMap, name, index) {
    var entity = equals($this_buildDeserializationNamesMap.yg(), SerialKind$ENUM$getInstance()) ? 'enum value' : 'property';
    // Inline function 'kotlin.collections.contains' call
    // Inline function 'kotlin.collections.containsKey' call
    if ((isInterface(_this__u8e3s4, KtMap) ? _this__u8e3s4 : THROW_CCE()).b2(name)) {
      throw decodingExceptionOf("The suggested name '" + name + "' for " + entity + ' ' + $this_buildDeserializationNamesMap.ch(index) + ' is already one of the names for ' + entity + ' ' + ($this_buildDeserializationNamesMap.ch(getValue(_this__u8e3s4, name)) + ' in ' + toString($this_buildDeserializationNamesMap)));
    }
    // Inline function 'kotlin.collections.set' call
    _this__u8e3s4.j2(name, index);
  }
  var properties_initialized_JsonNamesMap_kt_ljpf42;
  function _init_properties_JsonNamesMap_kt__cbbp0k() {
    var state = properties_initialized_JsonNamesMap_kt_ljpf42;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_JsonNamesMap_kt_ljpf42 = 0;
    try {
      JsonDeserializationNamesKey = new DescriptorSchemaCache$Key();
      JsonSerializationNamesKey = new DescriptorSchemaCache$Key();
    } catch ($p) {
      var reason = $p;
      properties_initialized_JsonNamesMap_kt_ljpf42 = 2;
      staticInitializationFailure(reason);
    }
  }
  var JsonPath$Tombstone$instance;
  var JsonPath$RedactedKey$instance;
  function JsonPath$Tombstone() {
  }
  function JsonPath$RedactedKey() {
  }
  function JsonPath$resize($this) {
    var newSize = imul($this.g15_1, 2);
    $this.e15_1 = copyOf($this.e15_1, newSize);
    var tmp = 0;
    var tmp_0 = new Int32Array(newSize);
    while (tmp < newSize) {
      tmp_0[tmp] = -1;
      tmp = tmp + 1 | 0;
    }
    var newIndices = tmp_0;
    // Inline function 'kotlin.collections.copyInto' call
    var this_0 = $this.f15_1;
    var endIndex = this_0.length;
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    arrayCopy(this_0, newIndices, 0, 0, endIndex);
    $this.f15_1 = newIndices;
  }
  function JsonPath(configuration) {
    this.c15_1 = configuration.w11_1;
    this.d15_1 = configuration.v11_1;
    // Inline function 'kotlin.arrayOfNulls' call
    this.e15_1 = Array(8);
    var tmp = 0;
    var tmp_0 = new Int32Array(8);
    while (tmp < 8) {
      tmp_0[tmp] = -1;
      tmp = tmp + 1 | 0;
    }
    this.f15_1 = tmp_0;
    this.g15_1 = -1;
  }
  protoOf(JsonPath).h15 = function (sd) {
    this.g15_1 = this.g15_1 + 1 | 0;
    var depth = this.g15_1;
    if (depth >= this.c15_1) {
      jsonTooNested(this.c15_1);
    }
    if (depth === this.e15_1.length) {
      JsonPath$resize(this);
    }
    this.e15_1[depth] = sd;
  };
  protoOf(JsonPath).i15 = function (index) {
    this.f15_1[this.g15_1] = index;
  };
  protoOf(JsonPath).j15 = function (key) {
    var tmp;
    if (!(this.f15_1[this.g15_1] === -2)) {
      this.g15_1 = this.g15_1 + 1 | 0;
      tmp = this.g15_1 === this.e15_1.length;
    } else {
      tmp = false;
    }
    if (tmp) {
      JsonPath$resize(this);
    }
    this.e15_1[this.g15_1] = this.d15_1 ? key : JsonPath$RedactedKey$instance;
    this.f15_1[this.g15_1] = -2;
  };
  protoOf(JsonPath).k15 = function () {
    if (this.f15_1[this.g15_1] === -2) {
      this.e15_1[this.g15_1] = JsonPath$Tombstone$instance;
    }
  };
  protoOf(JsonPath).l15 = function () {
    var depth = this.g15_1;
    if (this.f15_1[depth] === -2) {
      this.f15_1[depth] = -1;
      this.g15_1 = this.g15_1 - 1 | 0;
    }
    if (!(this.g15_1 === -1)) {
      this.g15_1 = this.g15_1 - 1 | 0;
    }
  };
  protoOf(JsonPath).m15 = function () {
    // Inline function 'kotlin.text.buildString' call
    // Inline function 'kotlin.apply' call
    var this_0 = StringBuilder$StringBuilder_init_$Create$_0();
    this_0.q('$');
    // Inline function 'kotlin.repeat' call
    var times = this.g15_1 + 1 | 0;
    var inductionVariable = 0;
    if (inductionVariable < times)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var element = this.e15_1[index];
        if (!(element == null) && isInterface(element, SerialDescriptor)) {
          if (equals(element.yg(), StructureKind$LIST$getInstance())) {
            if (!(this.f15_1[index] === -1)) {
              this_0.q('[');
              this_0.p9(this.f15_1[index]);
              this_0.q(']');
            }
          } else {
            var idx = this.f15_1[index];
            if (idx >= 0) {
              this_0.q('.');
              this_0.q(element.ch(idx));
            }
          }
        } else {
          if (element === JsonPath$RedactedKey$instance) {
            this_0.q('[<debug info disabled>]');
          } else {
            if (!(element === JsonPath$Tombstone$instance)) {
              this_0.q('[');
              this_0.q("'");
              this_0.w(element);
              this_0.q("'");
              this_0.q(']');
            }
          }
        }
      }
       while (inductionVariable < times);
    return this_0.toString();
  };
  protoOf(JsonPath).toString = function () {
    return this.m15();
  };
  function JsonSerializersModuleValidator$checkKind($this, descriptor, actualClass) {
    var kind = descriptor.yg();
    var tmp;
    if (kind instanceof PolymorphicKind) {
      tmp = true;
    } else {
      tmp = equals(kind, SerialKind$CONTEXTUAL$getInstance());
    }
    if (tmp) {
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$('Serializer for ' + actualClass.o() + " can't be registered as a subclass for polymorphic serialization " + ('because its kind ' + kind.toString() + ' is not concrete. To work with multiple hierarchies, register it as a base class.'));
    }
    if ($this.n15_1)
      return Unit$instance;
    if (!$this.o15_1)
      return Unit$instance;
    var tmp_0;
    var tmp_1;
    if (equals(kind, StructureKind$LIST$getInstance()) || equals(kind, StructureKind$MAP$getInstance())) {
      tmp_1 = true;
    } else {
      tmp_1 = kind instanceof PrimitiveKind;
    }
    if (tmp_1) {
      tmp_0 = true;
    } else {
      tmp_0 = kind instanceof SerialKind$ENUM;
    }
    if (tmp_0) {
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$('Serializer for ' + actualClass.o() + ' of kind ' + kind.toString() + ' cannot be serialized polymorphically with class discriminator.');
    }
  }
  function JsonSerializersModuleValidator(configuration) {
    this.n15_1 = configuration.m11_1;
    this.o15_1 = !configuration.u11_1.equals(ClassDiscriminatorMode$NONE$getInstance());
  }
  protoOf(JsonSerializersModuleValidator).dz = function (kClass, provider) {
  };
  protoOf(JsonSerializersModuleValidator).gz = function (baseClass, actualClass, actualSerializer) {
    var descriptor = actualSerializer.sf();
    JsonSerializersModuleValidator$checkKind(this, descriptor, actualClass);
  };
  protoOf(JsonSerializersModuleValidator).hz = function (baseClass, defaultSerializerProvider) {
  };
  protoOf(JsonSerializersModuleValidator).iz = function (baseClass, defaultDeserializerProvider) {
  };
  function encodeByWriter(json, writer, serializer, value) {
    var tmp = LexerMode$OBJ$getInstance();
    // Inline function 'kotlin.arrayOfNulls' call
    var size = get_entries().z();
    var tmp$ret$0 = Array(size);
    var encoder = StreamingJsonEncoder$StreamingJsonEncoder_init_$Create$(writer, json, tmp, tmp$ret$0);
    encoder.mk(serializer, value);
  }
  function JsonTreeReader$readObject($this) {
    // Inline function 'kotlinx.serialization.json.internal.JsonTreeReader.readObjectImpl' call
    var lastToken = $this.y15_1.d16(6);
    if ($this.y15_1.e16() === 4) {
      $this.y15_1.x14('Unexpected leading comma');
    }
    // Inline function 'kotlin.collections.linkedMapOf' call
    var result = LinkedHashMap$LinkedHashMap_init_$Create$();
    $l$loop: while ($this.y15_1.f16()) {
      var key = $this.z15_1 ? $this.y15_1.h16() : $this.y15_1.g16();
      $this.y15_1.d16(5);
      var element = $this.i16();
      // Inline function 'kotlin.collections.set' call
      result.j2(key, element);
      lastToken = $this.y15_1.j16();
      var tmp0_subject = lastToken;
      if (tmp0_subject !== 4)
        if (tmp0_subject === 7)
          break $l$loop;
        else {
          $this.y15_1.x14('Expected end of the object or comma');
        }
    }
    if (lastToken === 6) {
      $this.y15_1.d16(7);
    } else if (lastToken === 4) {
      if (!$this.a16_1) {
        invalidTrailingComma($this.y15_1);
      }
      $this.y15_1.d16(7);
    }
    return new JsonObject(result);
  }
  function JsonTreeReader$readObject_0($this, $receiver, $completion) {
    return (new JsonTreeReader$$readObjectCOROUTINE$($this, $receiver, $completion)).u7();
  }
  function JsonTreeReader$readArray($this) {
    var lastToken = $this.y15_1.j16();
    if ($this.y15_1.e16() === 4) {
      $this.y15_1.x14('Unexpected leading comma');
    }
    // Inline function 'kotlin.collections.arrayListOf' call
    var result = ArrayList$ArrayList_init_$Create$();
    $l$loop: while ($this.y15_1.f16()) {
      var element = $this.i16();
      result.y(element);
      lastToken = $this.y15_1.j16();
      if (!(lastToken === 4)) {
        var tmp0 = $this.y15_1;
        // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.require' call
        var condition = lastToken === 9;
        var position = tmp0.e10_1;
        if (!condition) {
          var tmp$ret$2 = 'Expected end of the array or comma';
          tmp0.x14(tmp$ret$2, position);
        }
        break $l$loop;
      }
    }
    if (lastToken === 8) {
      $this.y15_1.d16(9);
    } else if (lastToken === 4) {
      if (!$this.a16_1) {
        invalidTrailingComma($this.y15_1, 'array');
      }
      $this.y15_1.d16(9);
    }
    return new JsonArray(result);
  }
  function JsonTreeReader$readValue($this, isString) {
    var tmp;
    if ($this.z15_1 || !isString) {
      tmp = $this.y15_1.h16();
    } else {
      tmp = $this.y15_1.g16();
    }
    var string = tmp;
    if (!isString && string === 'null')
      return JsonNull$getInstance();
    return new JsonLiteral(string, isString);
  }
  function JsonTreeReader$readDeepRecursive($this) {
    return invoke(new DeepRecursiveFunction(JsonTreeReader$JsonTreeReader$readDeepRecursive$slambda_0($this, null)), Unit$instance);
  }
  function JsonTreeReader$JsonTreeReader$readDeepRecursive$slambda(this$0, resultContinuation) {
    this.g17_1 = this$0;
    CoroutineImpl.call(this, resultContinuation);
  }
  protoOf(JsonTreeReader$JsonTreeReader$readDeepRecursive$slambda).l17 = function ($this$DeepRecursiveFunction, it, $completion) {
    return this.m17($this$DeepRecursiveFunction, it, $completion).u7();
  };
  protoOf(JsonTreeReader$JsonTreeReader$readDeepRecursive$slambda).a8 = function (p1, p2, $completion) {
    var tmp = ensureNotNull(p1);
    var tmp_0 = tmp instanceof DeepRecursiveScope ? tmp : THROW_CCE();
    var tmp_1 = ensureNotNull(p2);
    return this.l17(tmp_0, tmp_1 instanceof Unit ? tmp_1 : THROW_CCE(), $completion);
  };
  protoOf(JsonTreeReader$JsonTreeReader$readDeepRecursive$slambda).u7 = function () {
    var suspendResult = this.o7_1;
    $sm: do
      try {
        var tmp = this.m7_1;
        switch (tmp) {
          case 0:
            this.n7_1 = 3;
            var tmp0_subject = this.g17_1.y15_1.e16();
            if (tmp0_subject === 1) {
              this.j17_1 = JsonTreeReader$readValue(this.g17_1, true);
              this.m7_1 = 2;
              continue $sm;
            } else {
              if (tmp0_subject === 0) {
                this.j17_1 = JsonTreeReader$readValue(this.g17_1, false);
                this.m7_1 = 2;
                continue $sm;
              } else {
                if (tmp0_subject === 6) {
                  this.k17_1 = this.g17_1;
                  this.k17_1.c16_1 = this.k17_1.c16_1 + 1 | 0;
                  if (this.k17_1.c16_1 >= this.k17_1.b16_1) {
                    jsonTooNested(this.k17_1.b16_1);
                  }
                  this.m7_1 = 1;
                  suspendResult = JsonTreeReader$readObject_0(this.g17_1, this.h17_1, this);
                  if (suspendResult === get_COROUTINE_SUSPENDED()) {
                    return suspendResult;
                  }
                  continue $sm;
                } else {
                  if (tmp0_subject === 8) {
                    var this_0 = this.g17_1;
                    this_0.c16_1 = this_0.c16_1 + 1 | 0;
                    if (this_0.c16_1 >= this_0.b16_1) {
                      jsonTooNested(this_0.b16_1);
                    }
                    var result = JsonTreeReader$readArray(this.g17_1);
                    this_0.c16_1 = this_0.c16_1 - 1 | 0;
                    this.j17_1 = result;
                    this.m7_1 = 2;
                    continue $sm;
                  } else {
                    this.g17_1.y15_1.x14("Can't begin reading element, unexpected token");
                  }
                }
              }
            }

            break;
          case 1:
            var result_0 = suspendResult;
            this.k17_1.c16_1 = this.k17_1.c16_1 - 1 | 0;
            this.j17_1 = result_0;
            this.m7_1 = 2;
            continue $sm;
          case 2:
            return this.j17_1;
          case 3:
            throw this.p7_1;
        }
      } catch ($p) {
        var e = $p;
        if (this.n7_1 === 3) {
          throw e;
        } else {
          this.m7_1 = this.n7_1;
          this.p7_1 = e;
        }
      }
     while (true);
  };
  protoOf(JsonTreeReader$JsonTreeReader$readDeepRecursive$slambda).m17 = function ($this$DeepRecursiveFunction, it, completion) {
    var i = new JsonTreeReader$JsonTreeReader$readDeepRecursive$slambda(this.g17_1, completion);
    i.h17_1 = $this$DeepRecursiveFunction;
    i.i17_1 = it;
    return i;
  };
  function JsonTreeReader$JsonTreeReader$readDeepRecursive$slambda_0(this$0, resultContinuation) {
    var i = new JsonTreeReader$JsonTreeReader$readDeepRecursive$slambda(this$0, resultContinuation);
    return constructCallableReference(function ($this$DeepRecursiveFunction, it, $completion) {
      return i.l17($this$DeepRecursiveFunction, it, $completion);
    }, 2);
  }
  function JsonTreeReader$$readObjectCOROUTINE$(_this__u8e3s4, _this__u8e3s4_0, resultContinuation) {
    CoroutineImpl.call(this, resultContinuation);
    this.s16_1 = _this__u8e3s4;
    this.t16_1 = _this__u8e3s4_0;
  }
  protoOf(JsonTreeReader$$readObjectCOROUTINE$).u7 = function () {
    var suspendResult = this.o7_1;
    $sm: do
      try {
        var tmp = this.m7_1;
        switch (tmp) {
          case 0:
            this.n7_1 = 5;
            this.v16_1 = this.s16_1;
            this.w16_1 = this.v16_1.y15_1.d16(6);
            if (this.v16_1.y15_1.e16() === 4) {
              this.v16_1.y15_1.x14('Unexpected leading comma');
            }

            this.u16_1 = LinkedHashMap$LinkedHashMap_init_$Create$();
            this.m7_1 = 1;
            continue $sm;
          case 1:
            if (!this.v16_1.y15_1.f16()) {
              this.m7_1 = 4;
              continue $sm;
            }

            this.x16_1 = this.v16_1.z15_1 ? this.v16_1.y15_1.h16() : this.v16_1.y15_1.g16();
            this.v16_1.y15_1.d16(5);
            this.m7_1 = 2;
            suspendResult = this.t16_1.jd(Unit$instance, this);
            if (suspendResult === get_COROUTINE_SUSPENDED()) {
              return suspendResult;
            }

            continue $sm;
          case 2:
            var element = suspendResult;
            var tmp0 = this.u16_1;
            var key = this.x16_1;
            tmp0.j2(key, element);
            this.w16_1 = this.v16_1.y15_1.j16();
            var tmp0_subject = this.w16_1;
            if (tmp0_subject === 4) {
              this.m7_1 = 3;
              continue $sm;
            } else {
              if (tmp0_subject === 7) {
                this.m7_1 = 4;
                continue $sm;
              } else {
                this.v16_1.y15_1.x14('Expected end of the object or comma');
              }
            }

            break;
          case 3:
            this.m7_1 = 1;
            continue $sm;
          case 4:
            if (this.w16_1 === 6) {
              this.v16_1.y15_1.d16(7);
            } else if (this.w16_1 === 4) {
              if (!this.v16_1.a16_1) {
                invalidTrailingComma(this.v16_1.y15_1);
              }
              this.v16_1.y15_1.d16(7);
            }

            return new JsonObject(this.u16_1);
          case 5:
            throw this.p7_1;
        }
      } catch ($p) {
        var e = $p;
        if (this.n7_1 === 5) {
          throw e;
        } else {
          this.m7_1 = this.n7_1;
          this.p7_1 = e;
        }
      }
     while (true);
  };
  function JsonTreeReader(configuration, lexer) {
    this.y15_1 = lexer;
    this.z15_1 = configuration.g11_1;
    this.a16_1 = configuration.s11_1;
    this.b16_1 = configuration.w11_1;
    this.c16_1 = this.y15_1.f10_1.g15_1;
  }
  protoOf(JsonTreeReader).i16 = function () {
    var token = this.y15_1.e16();
    var tmp;
    if (token === 1) {
      tmp = JsonTreeReader$readValue(this, true);
    } else if (token === 0) {
      tmp = JsonTreeReader$readValue(this, false);
    } else if (token === 6) {
      this.c16_1 = this.c16_1 + 1 | 0;
      if (this.c16_1 >= this.b16_1) {
        jsonTooNested(this.b16_1);
      }
      var result;
      if (this.c16_1 === 200) {
        this.c16_1 = this.c16_1 - 1 | 0;
        result = JsonTreeReader$readDeepRecursive(this);
      } else {
        result = JsonTreeReader$readObject(this);
        this.c16_1 = this.c16_1 - 1 | 0;
      }
      tmp = result;
    } else if (token === 8) {
      // Inline function 'kotlinx.serialization.json.internal.JsonTreeReader.withDepthControl' call
      this.c16_1 = this.c16_1 + 1 | 0;
      if (this.c16_1 >= this.b16_1) {
        jsonTooNested(this.b16_1);
      }
      var result_0 = JsonTreeReader$readArray(this);
      this.c16_1 = this.c16_1 - 1 | 0;
      tmp = result_0;
    } else {
      this.y15_1.x14('Cannot read Json element because of unexpected ' + tokenDescription(token));
    }
    return tmp;
  };
  function jsonTooNested(maxStackDepth) {
    throw decodingExceptionOf('Json input is too nested and may be impossible to parse without stack overflow.', 'Current nesting limit is ' + maxStackDepth + ". To adjust it, use 'maxNestingDepth' in 'Json {}' builder.");
  }
  var LexerMode$static_init_state;
  function LexerMode$static_init() {
    var state = LexerMode$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(LexerMode);
    }
    LexerMode$static_init_state = 0;
    try {
      LexerMode$OBJ$instance = new LexerMode('OBJ', 0, Char$__init__impl__fq95zl(123), Char$__init__impl__fq95zl(125));
      LexerMode$LIST$instance = new LexerMode('LIST', 1, Char$__init__impl__fq95zl(91), Char$__init__impl__fq95zl(93));
      LexerMode$MAP$instance = new LexerMode('MAP', 2, Char$__init__impl__fq95zl(123), Char$__init__impl__fq95zl(125));
      LexerMode$POLY_OBJ$instance = new LexerMode('POLY_OBJ', 3, Char$__init__impl__fq95zl(91), Char$__init__impl__fq95zl(93));
    } catch ($p) {
      var reason = $p;
      LexerMode$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  var LexerMode$OBJ$instance;
  var LexerMode$LIST$instance;
  var LexerMode$MAP$instance;
  var LexerMode$POLY_OBJ$instance;
  function LexerMode$values() {
    LexerMode$static_init();
    return [LexerMode$OBJ$getInstance(), LexerMode$LIST$getInstance(), LexerMode$MAP$getInstance(), LexerMode$POLY_OBJ$getInstance()];
  }
  function get_entries() {
    LexerMode$static_init();
    if (LexerMode$ENTRIES == null)
      LexerMode$ENTRIES = enumEntries(LexerMode$values());
    return LexerMode$ENTRIES;
  }
  function LexerMode$OBJ$getInstance() {
    LexerMode$static_init();
    return LexerMode$OBJ$instance;
  }
  function LexerMode$LIST$getInstance() {
    LexerMode$static_init();
    return LexerMode$LIST$instance;
  }
  function LexerMode$MAP$getInstance() {
    LexerMode$static_init();
    return LexerMode$MAP$instance;
  }
  function LexerMode$POLY_OBJ$getInstance() {
    LexerMode$static_init();
    return LexerMode$POLY_OBJ$instance;
  }
  var LexerMode$ENTRIES;
  function LexerMode(name, ordinal, begin, end) {
    Enum.call(this, name, ordinal);
    this.p17_1 = begin;
    this.q17_1 = end;
  }
  function modeFor(_this__u8e3s4, desc) {
    var tmp0_subject = desc.yg();
    var tmp;
    if (tmp0_subject instanceof PolymorphicKind) {
      tmp = LexerMode$POLY_OBJ$getInstance();
    } else {
      if (equals(tmp0_subject, StructureKind$LIST$getInstance())) {
        tmp = LexerMode$LIST$getInstance();
      } else {
        if (equals(tmp0_subject, StructureKind$MAP$getInstance())) {
          // Inline function 'kotlinx.serialization.json.internal.selectMapMode' call
          var keyDescriptor = carrierDescriptor(desc.fh(0), _this__u8e3s4.jj());
          var keyKind = keyDescriptor.yg();
          var tmp_0;
          var tmp_1;
          if (keyKind instanceof PrimitiveKind) {
            tmp_1 = true;
          } else {
            tmp_1 = equals(keyKind, SerialKind$ENUM$getInstance());
          }
          if (tmp_1) {
            tmp_0 = LexerMode$MAP$getInstance();
          } else {
            if (_this__u8e3s4.mz_1.h11_1) {
              tmp_0 = LexerMode$LIST$getInstance();
            } else {
              throw InvalidKeyKindException(keyDescriptor);
            }
          }
          tmp = tmp_0;
        } else {
          tmp = LexerMode$OBJ$getInstance();
        }
      }
    }
    return tmp;
  }
  function carrierDescriptor(_this__u8e3s4, module_0) {
    var tmp;
    if (equals(_this__u8e3s4.yg(), SerialKind$CONTEXTUAL$getInstance())) {
      var tmp0_safe_receiver = getContextualDescriptor(module_0, _this__u8e3s4);
      var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : carrierDescriptor(tmp0_safe_receiver, module_0);
      tmp = tmp1_elvis_lhs == null ? _this__u8e3s4 : tmp1_elvis_lhs;
    } else if (_this__u8e3s4.zg()) {
      tmp = carrierDescriptor(_this__u8e3s4.fh(0), module_0);
    } else {
      tmp = _this__u8e3s4;
    }
    return tmp;
  }
  function classDiscriminator(_this__u8e3s4, json) {
    var _iterator__ex2g4s = _this__u8e3s4.bh().t();
    while (_iterator__ex2g4s.u()) {
      var annotation = _iterator__ex2g4s.v();
      if (annotation instanceof JsonClassDiscriminator)
        return annotation.r17_1;
    }
    return json.mz_1.n11_1;
  }
  function access$checkEncodingConflicts$tPolymorphicKt($receiver, serializer, actualSerializer, classDiscriminator) {
    return checkEncodingConflicts($receiver, serializer, actualSerializer, classDiscriminator);
  }
  function checkKind(kind) {
    if (kind instanceof SerialKind$ENUM) {
      // Inline function 'kotlin.error' call
      var message = "Enums cannot be serialized polymorphically with 'type' parameter. You can use 'JsonBuilder.useArrayPolymorphism' instead";
      throw IllegalStateException$IllegalStateException_init_$Create$(toString(message));
    }
    if (kind instanceof PrimitiveKind) {
      // Inline function 'kotlin.error' call
      var message_0 = "Primitives cannot be serialized polymorphically with 'type' parameter. You can use 'JsonBuilder.useArrayPolymorphism' instead";
      throw IllegalStateException$IllegalStateException_init_$Create$(toString(message_0));
    }
    if (kind instanceof PolymorphicKind) {
      // Inline function 'kotlin.error' call
      var message_1 = 'Actual serializer for polymorphic cannot be polymorphic itself';
      throw IllegalStateException$IllegalStateException_init_$Create$(toString(message_1));
    }
  }
  function checkEncodingConflicts(_this__u8e3s4, serializer, actualSerializer, classDiscriminator) {
    if (getJsonEncodedNames(actualSerializer.sf(), _this__u8e3s4).x1(classDiscriminator)) {
      var baseName = serializer.sf().xg();
      var actualName = actualSerializer.sf().xg();
      var text = _this__u8e3s4.mz_1.u11_1.equals(ClassDiscriminatorMode$ALL_JSON_OBJECTS$getInstance()) && baseName === actualName ? 'in ALL_JSON_OBJECTS class discriminator mode' : "as base class '" + baseName + "'";
      var tmp0_shortMessage = "Class '" + actualName + "' cannot be serialized " + text + ' because' + (" it has property name that conflicts with JSON class discriminator '" + classDiscriminator + "'.");
      var tmp1_hint = 'You can either change class discriminator in JsonConfiguration, or rename property with @SerialName annotation.';
      throw new JsonEncodingException(tmp0_shortMessage, actualName, tmp1_hint);
    }
  }
  function PolymorphicJsonDecoder() {
  }
  function DescriptorSchemaCache$Key() {
  }
  function DescriptorSchemaCache() {
    this.y14_1 = createMapForCache(16);
  }
  protoOf(DescriptorSchemaCache).t17 = function (descriptor, key, value) {
    // Inline function 'kotlin.collections.getOrPut' call
    var this_0 = this.y14_1;
    var value_0 = this_0.d2(descriptor);
    var tmp;
    if (value_0 == null) {
      var answer = createMapForCache(2);
      this_0.j2(descriptor, answer);
      tmp = answer;
    } else {
      tmp = value_0;
    }
    var tmp0 = tmp;
    var tmp2 = key instanceof DescriptorSchemaCache$Key ? key : THROW_CCE();
    // Inline function 'kotlin.collections.set' call
    var value_1 = !(value == null) ? value : THROW_CCE();
    tmp0.j2(tmp2, value_1);
  };
  protoOf(DescriptorSchemaCache).z14 = function (descriptor, key, defaultValue) {
    var tmp0_safe_receiver = this.u17(descriptor, key);
    if (tmp0_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      return tmp0_safe_receiver;
    }
    var value = defaultValue();
    this.t17(descriptor, key, value);
    return value;
  };
  protoOf(DescriptorSchemaCache).u17 = function (descriptor, key) {
    var tmp0_safe_receiver = this.y14_1.d2(descriptor);
    var tmp;
    if (tmp0_safe_receiver == null) {
      tmp = null;
    } else {
      tmp = tmp0_safe_receiver.d2(key instanceof DescriptorSchemaCache$Key ? key : THROW_CCE());
    }
    var tmp_0 = tmp;
    return !(tmp_0 == null) && !(tmp_0 == null) ? tmp_0 : null;
  };
  var StreamingJsonDecoder$static_init_state;
  function StreamingJsonDecoder$static_init() {
    var state = StreamingJsonDecoder$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(StreamingJsonDecoder);
    }
    StreamingJsonDecoder$static_init_state = 0;
    try {
      AbstractDecoder$static_init();
    } catch ($p) {
      var reason = $p;
      StreamingJsonDecoder$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function StreamingJsonDecoder$DiscriminatorHolder(discriminatorToSkip) {
    this.v17_1 = discriminatorToSkip;
  }
  function StreamingJsonDecoder$trySkip($this, $receiver, unknownKey) {
    if ($receiver == null)
      return false;
    if ($receiver.v17_1 === unknownKey) {
      $receiver.v17_1 = null;
      return true;
    }
    return false;
  }
  function StreamingJsonDecoder$skipLeftoverElements($this, descriptor) {
    while (!($this.lj(descriptor) === -1)) {
    }
  }
  function StreamingJsonDecoder$checkLeadingComma($this) {
    if ($this.xz_1.e16() === 4) {
      $this.xz_1.x14('Unexpected leading comma');
    }
  }
  function StreamingJsonDecoder$decodeMapIndex($this) {
    var hasComma = false;
    var decodingKey = !(($this.zz_1 % 2 | 0) === 0);
    if (decodingKey) {
      if (!($this.zz_1 === -1)) {
        hasComma = $this.xz_1.x17();
      }
    } else {
      $this.xz_1.w17(Char$__init__impl__fq95zl(58));
    }
    var tmp;
    if ($this.xz_1.f16()) {
      if (decodingKey) {
        if ($this.zz_1 === -1) {
          var tmp0 = $this.xz_1;
          // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.require' call
          var condition = !hasComma;
          var position = tmp0.e10_1;
          if (!condition) {
            var tmp$ret$1 = 'Unexpected leading comma';
            tmp0.x14(tmp$ret$1, position);
          }
        } else {
          var tmp0_0 = $this.xz_1;
          // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.require' call
          var condition_0 = hasComma;
          var position_0 = tmp0_0.e10_1;
          if (!condition_0) {
            var tmp$ret$3 = 'Expected comma after the key-value pair';
            tmp0_0.x14(tmp$ret$3, position_0);
          }
        }
      }
      $this.zz_1 = $this.zz_1 + 1 | 0;
      tmp = $this.zz_1;
    } else {
      if (hasComma && !$this.vz_1.mz_1.s11_1) {
        invalidTrailingComma($this.xz_1);
      }
      tmp = -1;
    }
    return tmp;
  }
  function StreamingJsonDecoder$coerceInputValue($this, descriptor, index) {
    var tmp0 = $this.vz_1;
    var tmp$ret$0;
    $l$block_2: {
      // Inline function 'kotlinx.serialization.json.internal.tryCoerceValue' call
      var isOptional = descriptor.gh(index);
      var elementDescriptor = descriptor.fh(index);
      var tmp;
      if (isOptional && !elementDescriptor.tg()) {
        tmp = $this.xz_1.y17(true);
      } else {
        tmp = false;
      }
      if (tmp) {
        tmp$ret$0 = true;
        break $l$block_2;
      }
      if (equals(elementDescriptor.yg(), SerialKind$ENUM$getInstance())) {
        var tmp_0;
        if (elementDescriptor.tg()) {
          tmp_0 = $this.xz_1.y17(false);
        } else {
          tmp_0 = false;
        }
        if (tmp_0) {
          tmp$ret$0 = false;
          break $l$block_2;
        }
        var tmp0_elvis_lhs = $this.xz_1.z17($this.b10_1.g11_1);
        var tmp_1;
        if (tmp0_elvis_lhs == null) {
          tmp$ret$0 = false;
          break $l$block_2;
        } else {
          tmp_1 = tmp0_elvis_lhs;
        }
        var enumValue = tmp_1;
        var enumIndex = getJsonNameIndex(elementDescriptor, tmp0, enumValue);
        var coerceToNull = !tmp0.mz_1.j11_1 && elementDescriptor.tg();
        if (enumIndex === -3 && (isOptional || coerceToNull)) {
          $this.xz_1.g16();
          tmp$ret$0 = true;
          break $l$block_2;
        }
      }
      tmp$ret$0 = false;
    }
    return tmp$ret$0;
  }
  function StreamingJsonDecoder$decodeObjectIndex($this, descriptor) {
    var hasComma = $this.xz_1.x17();
    while ($this.xz_1.f16()) {
      hasComma = false;
      var key = StreamingJsonDecoder$decodeStringKey($this);
      $this.xz_1.w17(Char$__init__impl__fq95zl(58));
      var index = getJsonNameIndex(descriptor, $this.vz_1, key);
      var tmp;
      if (!(index === -3)) {
        var tmp_0;
        if ($this.b10_1.l11_1 && StreamingJsonDecoder$coerceInputValue($this, descriptor, index)) {
          hasComma = $this.xz_1.x17();
          tmp_0 = false;
        } else {
          var tmp0_safe_receiver = $this.c10_1;
          if (tmp0_safe_receiver == null)
            null;
          else {
            tmp0_safe_receiver.u14(index);
          }
          return index;
        }
        tmp = tmp_0;
      } else {
        tmp = true;
      }
      var isUnknown = tmp;
      if (isUnknown) {
        hasComma = StreamingJsonDecoder$handleUnknown($this, descriptor, key);
      }
    }
    if (hasComma && !$this.vz_1.mz_1.s11_1) {
      invalidTrailingComma($this.xz_1);
    }
    var tmp1_safe_receiver = $this.c10_1;
    var tmp2_elvis_lhs = tmp1_safe_receiver == null ? null : tmp1_safe_receiver.v14();
    return tmp2_elvis_lhs == null ? -1 : tmp2_elvis_lhs;
  }
  function StreamingJsonDecoder$handleUnknown($this, descriptor, key) {
    if (ignoreUnknownKeys(descriptor, $this.vz_1) || StreamingJsonDecoder$trySkip($this, $this.a10_1, key)) {
      $this.xz_1.b18($this.b10_1.g11_1);
    } else {
      $this.xz_1.f10_1.l15();
      $this.xz_1.a18(key);
    }
    return $this.xz_1.x17();
  }
  function StreamingJsonDecoder$decodeListIndex($this) {
    var hasComma = $this.xz_1.x17();
    var tmp;
    if ($this.xz_1.f16()) {
      if (!($this.zz_1 === -1) && !hasComma) {
        $this.xz_1.x14('Expected end of the array or comma');
      }
      $this.zz_1 = $this.zz_1 + 1 | 0;
      tmp = $this.zz_1;
    } else {
      if (hasComma && !$this.vz_1.mz_1.s11_1) {
        invalidTrailingComma($this.xz_1, 'array');
      }
      tmp = -1;
    }
    return tmp;
  }
  function StreamingJsonDecoder$decodeStringKey($this) {
    var tmp;
    if ($this.b10_1.g11_1) {
      tmp = $this.xz_1.d18();
    } else {
      tmp = $this.xz_1.c18();
    }
    return tmp;
  }
  function StreamingJsonDecoder(json, mode, lexer, descriptor, discriminatorHolder) {
    StreamingJsonDecoder$static_init();
    AbstractDecoder.call(this);
    this.vz_1 = json;
    this.wz_1 = mode;
    this.xz_1 = lexer;
    this.yz_1 = this.vz_1.jj();
    this.zz_1 = -1;
    this.a10_1 = discriminatorHolder;
    this.b10_1 = this.vz_1.mz_1;
    this.c10_1 = this.b10_1.j11_1 ? null : new JsonElementMarker(descriptor);
  }
  protoOf(StreamingJsonDecoder).x11 = function () {
    return this.vz_1;
  };
  protoOf(StreamingJsonDecoder).jj = function () {
    return this.yz_1;
  };
  protoOf(StreamingJsonDecoder).s17 = function () {
    var tmp0_safe_receiver = this.a10_1;
    return tmp0_safe_receiver == null ? null : tmp0_safe_receiver.v17_1;
  };
  protoOf(StreamingJsonDecoder).y11 = function () {
    return (new JsonTreeReader(this.vz_1.mz_1, this.xz_1)).i16();
  };
  protoOf(StreamingJsonDecoder).ti = function (deserializer) {
    try {
      var tmp;
      if (!(deserializer instanceof AbstractPolymorphicSerializer)) {
        tmp = true;
      } else {
        tmp = this.vz_1.mz_1.m11_1;
      }
      if (tmp) {
        return deserializer.uf(this);
      }
      var discriminator = classDiscriminator(deserializer.sf(), this.vz_1);
      var tmp0_elvis_lhs = this.xz_1.e18(discriminator, this.b10_1.g11_1);
      var tmp_0;
      if (tmp0_elvis_lhs == null) {
        var tmp2 = isInterface(deserializer, DeserializationStrategy) ? deserializer : THROW_CCE();
        var tmp$ret$0;
        $l$block: {
          // Inline function 'kotlinx.serialization.json.internal.decodeSerializableValuePolymorphic' call
          var tmp_1;
          if (!(tmp2 instanceof AbstractPolymorphicSerializer)) {
            tmp_1 = true;
          } else {
            tmp_1 = this.x11().mz_1.m11_1;
          }
          if (tmp_1) {
            tmp$ret$0 = tmp2.uf(this);
            break $l$block;
          }
          var discriminator_0 = classDiscriminator(tmp2.sf(), this.x11());
          var tmp2_0 = this.y11();
          // Inline function 'kotlinx.serialization.json.internal.cast' call
          var serialName = tmp2.sf().xg();
          if (!(tmp2_0 instanceof JsonObject)) {
            var tmp2_1 = 'Expected ' + getKClass(JsonObject).o() + ', but had ' + getKClassFromExpression(tmp2_0).o() + ' as the serialized body of ' + serialName;
            // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
            var path = this.xz_1.f10_1.m15();
            var tmp_2;
            if (this.x11().mz_1.v11_1) {
              var tmp$ret$6 = toString(tmp2_0);
              tmp_2 = toString(minify(tmp$ret$6));
            } else {
              tmp_2 = null;
            }
            var inputValue = tmp_2;
            throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_1, path, null, inputValue), tmp2_1, -1, path, inputValue, null);
          }
          var jsonTree = tmp2_0;
          var tmp0_safe_receiver = jsonTree.d12(discriminator_0);
          var tmp1_safe_receiver = tmp0_safe_receiver == null ? null : get_jsonPrimitive(tmp0_safe_receiver);
          var type = tmp1_safe_receiver == null ? null : get_contentOrNull(tmp1_safe_receiver);
          var tmp_3;
          try {
            tmp_3 = findPolymorphicSerializer(tmp2, this, type);
          } catch ($p) {
            if ($p instanceof SerializationException) {
              var it = $p;
              // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
              var shortMessage = ensureNotNull(it.message);
              var tmp_4;
              if (this.x11().mz_1.v11_1) {
                var tmp$ret$10 = jsonTree.toString();
                tmp_4 = toString(minify(tmp$ret$10));
              } else {
                tmp_4 = null;
              }
              var inputValue_0 = tmp_4;
              throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, shortMessage, null, null, inputValue_0), shortMessage, -1, null, inputValue_0, null);
            } else {
              throw $p;
            }
          }
          var tmp_5 = tmp_3;
          var actualSerializer = isInterface(tmp_5, DeserializationStrategy) ? tmp_5 : THROW_CCE();
          tmp$ret$0 = readPolymorphicJson(this.x11(), discriminator_0, jsonTree, actualSerializer);
        }
        return tmp$ret$0;
      } else {
        tmp_0 = tmp0_elvis_lhs;
      }
      var type_0 = tmp_0;
      var tmp_6;
      try {
        tmp_6 = findPolymorphicSerializer(deserializer, this, type_0);
      } catch ($p_0) {
        var tmp_7;
        if ($p_0 instanceof SerializationException) {
          var it_0 = $p_0;
          var message = removeSuffix(substringBefore(ensureNotNull(it_0.message), Char$__init__impl__fq95zl(10)), '.');
          var hint = substringAfter(ensureNotNull(it_0.message), Char$__init__impl__fq95zl(10), '');
          this.xz_1.x14(message, VOID, hint);
        } else {
          throw $p_0;
        }
        tmp_6 = tmp_7;
      }
      var tmp_8 = tmp_6;
      var actualSerializer_0 = isInterface(tmp_8, DeserializationStrategy) ? tmp_8 : THROW_CCE();
      this.a10_1 = new StreamingJsonDecoder$DiscriminatorHolder(discriminator);
      return actualSerializer_0.uf(this);
    } catch ($p_1) {
      if ($p_1 instanceof MissingFieldException) {
        var e = $p_1;
        if (contains_0(ensureNotNull(e.message), 'at path'))
          throw e;
        throw missingFieldExceptionWithNewMessage(e, plus(e.message, ' at path: ') + this.xz_1.f10_1.m15());
      } else {
        throw $p_1;
      }
    }
  };
  protoOf(StreamingJsonDecoder).ui = function (descriptor) {
    var newMode = modeFor(this.vz_1, descriptor);
    this.xz_1.f10_1.h15(descriptor);
    this.xz_1.w17(newMode.p17_1);
    StreamingJsonDecoder$checkLeadingComma(this);
    switch (newMode.m2_1) {
      case 1:
      case 2:
      case 3:
        var tmp = new StreamingJsonDecoder(this.vz_1, newMode, this.xz_1, descriptor, this.a10_1);
        break;
      default:
        var tmp_0;
        if (this.wz_1.equals(newMode) && this.vz_1.mz_1.j11_1) {
          tmp_0 = this;
        } else {
          tmp_0 = new StreamingJsonDecoder(this.vz_1, newMode, this.xz_1, descriptor, this.a10_1);
        }

        tmp = tmp_0;
        break;
    }
    return tmp;
  };
  protoOf(StreamingJsonDecoder).vi = function (descriptor) {
    if (descriptor.ah() === 0 && ignoreUnknownKeys(descriptor, this.vz_1)) {
      StreamingJsonDecoder$skipLeftoverElements(this, descriptor);
    }
    if (this.xz_1.x17() && !this.vz_1.mz_1.s11_1) {
      invalidTrailingComma(this.xz_1, '');
    }
    this.xz_1.w17(this.wz_1.q17_1);
    this.xz_1.f10_1.l15();
  };
  protoOf(StreamingJsonDecoder).fi = function () {
    var tmp;
    var tmp0_safe_receiver = this.c10_1;
    var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.t14_1;
    if (!(tmp1_elvis_lhs == null ? false : tmp1_elvis_lhs)) {
      tmp = !this.xz_1.f18();
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(StreamingJsonDecoder).gi = function () {
    return null;
  };
  protoOf(StreamingJsonDecoder).gj = function (descriptor, index, deserializer, previousValue) {
    var isMapKey = this.wz_1.equals(LexerMode$MAP$getInstance()) && (index & 1) === 0;
    if (isMapKey) {
      this.xz_1.f10_1.k15();
    }
    var value = protoOf(AbstractDecoder).gj.call(this, descriptor, index, deserializer, previousValue);
    if (isMapKey) {
      this.xz_1.f10_1.j15(value);
    }
    return value;
  };
  protoOf(StreamingJsonDecoder).lj = function (descriptor) {
    var index;
    switch (this.wz_1.m2_1) {
      case 0:
        index = StreamingJsonDecoder$decodeObjectIndex(this, descriptor);
        break;
      case 2:
        index = StreamingJsonDecoder$decodeMapIndex(this);
        break;
      default:
        index = StreamingJsonDecoder$decodeListIndex(this);
        break;
    }
    if (!this.wz_1.equals(LexerMode$MAP$getInstance())) {
      this.xz_1.f10_1.i15(index);
    }
    return index;
  };
  protoOf(StreamingJsonDecoder).hi = function () {
    return this.xz_1.g18();
  };
  protoOf(StreamingJsonDecoder).ii = function () {
    var value = this.xz_1.h18();
    if (!equalsLong(value, fromInt(convertToByte(value)))) {
      this.xz_1.x14("Failed to parse byte for input '" + value.toString() + "'");
    }
    return convertToByte(value);
  };
  protoOf(StreamingJsonDecoder).ji = function () {
    var value = this.xz_1.h18();
    if (!equalsLong(value, fromInt(convertToShort(value)))) {
      this.xz_1.x14("Failed to parse short for input '" + value.toString() + "'");
    }
    return convertToShort(value);
  };
  protoOf(StreamingJsonDecoder).ki = function () {
    var value = this.xz_1.h18();
    if (!equalsLong(value, fromInt(convertToInt(value)))) {
      this.xz_1.x14("Failed to parse int for input '" + value.toString() + "'");
    }
    return convertToInt(value);
  };
  protoOf(StreamingJsonDecoder).li = function () {
    return this.xz_1.h18();
  };
  protoOf(StreamingJsonDecoder).mi = function () {
    var tmp0 = this.xz_1;
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.parseString' call
      var input = tmp0.h16();
      try {
        // Inline function 'kotlin.text.toFloat' call
        // Inline function 'kotlin.js.unsafeCast' call
        // Inline function 'kotlin.js.asDynamic' call
        tmp$ret$0 = toDouble(input);
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          tmp0.x14("Failed to parse type '" + 'float' + "' for input '" + input + "'");
        } else {
          throw $p;
        }
      }
    }
    var result = tmp$ret$0;
    var specialFp = this.vz_1.mz_1.o11_1;
    if (specialFp || isFinite(result))
      return result;
    throwInvalidFloatingPointDecoded(this.xz_1, result);
  };
  protoOf(StreamingJsonDecoder).ni = function () {
    var tmp0 = this.xz_1;
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.parseString' call
      var input = tmp0.h16();
      try {
        tmp$ret$0 = toDouble(input);
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          tmp0.x14("Failed to parse type '" + 'double' + "' for input '" + input + "'");
        } else {
          throw $p;
        }
      }
    }
    var result = tmp$ret$0;
    var specialFp = this.vz_1.mz_1.o11_1;
    if (specialFp || isFinite_0(result))
      return result;
    throwInvalidFloatingPointDecoded(this.xz_1, result);
  };
  protoOf(StreamingJsonDecoder).oi = function () {
    var string = this.xz_1.h16();
    if (!(string.length === 1)) {
      this.xz_1.x14("Expected single char, but got '" + string + "'");
    }
    return charCodeAt(string, 0);
  };
  protoOf(StreamingJsonDecoder).pi = function () {
    var tmp;
    if (this.b10_1.g11_1) {
      tmp = this.xz_1.d18();
    } else {
      tmp = this.xz_1.g16();
    }
    return tmp;
  };
  protoOf(StreamingJsonDecoder).ri = function (descriptor) {
    return get_isUnsignedNumber(descriptor) ? new JsonDecoderForUnsignedTypes(this.xz_1, this.vz_1) : protoOf(AbstractDecoder).ri.call(this, descriptor);
  };
  protoOf(StreamingJsonDecoder).qi = function (enumDescriptor) {
    return getJsonNameIndexOrThrow(enumDescriptor, this.vz_1, this.pi(), ' at path ' + this.xz_1.f10_1.m15());
  };
  var JsonDecoderForUnsignedTypes$static_init_state;
  function JsonDecoderForUnsignedTypes$static_init() {
    var state = JsonDecoderForUnsignedTypes$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(JsonDecoderForUnsignedTypes);
    }
    JsonDecoderForUnsignedTypes$static_init_state = 0;
    try {
      AbstractDecoder$static_init();
    } catch ($p) {
      var reason = $p;
      JsonDecoderForUnsignedTypes$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function JsonDecoderForUnsignedTypes(lexer, json) {
    JsonDecoderForUnsignedTypes$static_init();
    AbstractDecoder.call(this);
    this.i18_1 = lexer;
    this.j18_1 = json.jj();
  }
  protoOf(JsonDecoderForUnsignedTypes).jj = function () {
    return this.j18_1;
  };
  protoOf(JsonDecoderForUnsignedTypes).lj = function (descriptor) {
    // Inline function 'kotlin.error' call
    var message = 'unsupported';
    throw IllegalStateException$IllegalStateException_init_$Create$(toString(message));
  };
  protoOf(JsonDecoderForUnsignedTypes).ki = function () {
    var tmp0 = this.i18_1;
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.parseString' call
      var input = tmp0.h16();
      try {
        // Inline function 'kotlin.UInt.toInt' call
        var this_0 = toUInt(input);
        tmp$ret$0 = UInt$__get_data__impl__yvdep0(this_0);
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          tmp0.x14("Failed to parse type '" + 'UInt' + "' for input '" + input + "'");
        } else {
          throw $p;
        }
      }
    }
    return tmp$ret$0;
  };
  protoOf(JsonDecoderForUnsignedTypes).li = function () {
    var tmp0 = this.i18_1;
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.parseString' call
      var input = tmp0.h16();
      try {
        // Inline function 'kotlin.ULong.toLong' call
        var this_0 = toULong(input);
        tmp$ret$0 = ULong$__get_data__impl__cmi1vp(this_0);
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          tmp0.x14("Failed to parse type '" + 'ULong' + "' for input '" + input + "'");
        } else {
          throw $p;
        }
      }
    }
    return tmp$ret$0;
  };
  protoOf(JsonDecoderForUnsignedTypes).ii = function () {
    var tmp0 = this.i18_1;
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.parseString' call
      var input = tmp0.h16();
      try {
        // Inline function 'kotlin.UByte.toByte' call
        var this_0 = toUByte(input);
        tmp$ret$0 = UByte$__get_data__impl__8eji49(this_0);
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          tmp0.x14("Failed to parse type '" + 'UByte' + "' for input '" + input + "'");
        } else {
          throw $p;
        }
      }
    }
    return tmp$ret$0;
  };
  protoOf(JsonDecoderForUnsignedTypes).ji = function () {
    var tmp0 = this.i18_1;
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.parseString' call
      var input = tmp0.h16();
      try {
        // Inline function 'kotlin.UShort.toShort' call
        var this_0 = toUShort(input);
        tmp$ret$0 = UShort$__get_data__impl__lsr6bz(this_0);
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          tmp0.x14("Failed to parse type '" + 'UShort' + "' for input '" + input + "'");
        } else {
          throw $p;
        }
      }
    }
    return tmp$ret$0;
  };
  function get_unsignedNumberDescriptors() {
    _init_properties_StreamingJsonEncoder_kt__pn1bsi();
    return unsignedNumberDescriptors;
  }
  var unsignedNumberDescriptors;
  function StreamingJsonEncoder$StreamingJsonEncoder_init_$Init$(output, json, mode, modeReuseCache, $this) {
    StreamingJsonEncoder.call($this, Composer_0(output, json), json, mode, modeReuseCache);
    return $this;
  }
  function StreamingJsonEncoder$StreamingJsonEncoder_init_$Create$(output, json, mode, modeReuseCache) {
    return StreamingJsonEncoder$StreamingJsonEncoder_init_$Init$(output, json, mode, modeReuseCache, objectCreate(protoOf(StreamingJsonEncoder)));
  }
  function StreamingJsonEncoder$encodeTypeInfo($this, discriminator, serialName) {
    $this.p15_1.r13();
    $this.yj(discriminator);
    $this.p15_1.u13(Char$__init__impl__fq95zl(58));
    $this.p15_1.t13();
    $this.yj(serialName);
  }
  function StreamingJsonEncoder(composer, json, mode, modeReuseCache) {
    AbstractEncoder.call(this);
    this.p15_1 = composer;
    this.q15_1 = json;
    this.r15_1 = mode;
    this.s15_1 = modeReuseCache;
    this.t15_1 = this.q15_1.jj();
    this.u15_1 = this.q15_1.mz_1;
    this.v15_1 = false;
    this.w15_1 = null;
    this.x15_1 = null;
    var i = this.r15_1.m2_1;
    if (!(this.s15_1 == null)) {
      if (!(this.s15_1[i] === null) || !(this.s15_1[i] === this)) {
        this.s15_1[i] = this;
      }
    }
  }
  protoOf(StreamingJsonEncoder).x11 = function () {
    return this.q15_1;
  };
  protoOf(StreamingJsonEncoder).jj = function () {
    return this.t15_1;
  };
  protoOf(StreamingJsonEncoder).rk = function (descriptor, index) {
    return this.u15_1.e11_1;
  };
  protoOf(StreamingJsonEncoder).mk = function (serializer, value) {
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.encodePolymorphically' call
      if (this.x11().mz_1.m11_1) {
        serializer.tf(this, value);
        break $l$block;
      }
      var isPolymorphicSerializer = serializer instanceof AbstractPolymorphicSerializer;
      var tmp;
      if (isPolymorphicSerializer) {
        tmp = !this.x11().mz_1.u11_1.equals(ClassDiscriminatorMode$NONE$getInstance());
      } else {
        switch (this.x11().mz_1.u11_1.m2_1) {
          case 0:
          case 2:
            var tmp_0 = false;
            break;
          case 1:
            // Inline function 'kotlin.let' call

            var it = serializer.sf().yg();
            tmp_0 = equals(it, StructureKind$CLASS$getInstance()) || equals(it, StructureKind$OBJECT$getInstance());
            break;
          default:
            noWhenBranchMatchedException();
            break;
        }
        tmp = tmp_0;
      }
      var needDiscriminator = tmp;
      var baseClassDiscriminator = needDiscriminator ? classDiscriminator(serializer.sf(), this.x11()) : null;
      var tmp_1;
      if (isPolymorphicSerializer) {
        var casted = serializer instanceof AbstractPolymorphicSerializer ? serializer : THROW_CCE();
        $l$block_0: {
          // Inline function 'kotlin.requireNotNull' call
          if (value == null) {
            var message = 'Value for serializer ' + toString(serializer.sf()) + ' should always be non-null. Please report issue to the kotlinx.serialization tracker.';
            throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
          } else {
            break $l$block_0;
          }
        }
        var actual = findPolymorphicSerializer_0(casted, this, value);
        tmp_1 = isInterface(actual, SerializationStrategy) ? actual : THROW_CCE();
      } else {
        tmp_1 = serializer;
      }
      var actualSerializer = tmp_1;
      if (!(baseClassDiscriminator == null)) {
        access$checkEncodingConflicts$tPolymorphicKt(this.x11(), serializer, actualSerializer, baseClassDiscriminator);
        checkKind(actualSerializer.sf().yg());
        var serialName = actualSerializer.sf().xg();
        this.w15_1 = baseClassDiscriminator;
        this.x15_1 = serialName;
      }
      actualSerializer.tf(this, value);
    }
  };
  protoOf(StreamingJsonEncoder).ui = function (descriptor) {
    var newMode = modeFor(this.q15_1, descriptor);
    if (!(newMode.p17_1 === Char$__init__impl__fq95zl(0))) {
      this.p15_1.u13(newMode.p17_1);
      this.p15_1.p13();
    }
    var discriminator = this.w15_1;
    if (!(discriminator == null)) {
      var tmp0_elvis_lhs = this.x15_1;
      StreamingJsonEncoder$encodeTypeInfo(this, discriminator, tmp0_elvis_lhs == null ? descriptor.xg() : tmp0_elvis_lhs);
      this.w15_1 = null;
      this.x15_1 = null;
    }
    if (this.r15_1.equals(newMode)) {
      return this;
    }
    var tmp1_safe_receiver = this.s15_1;
    var tmp2_elvis_lhs = tmp1_safe_receiver == null ? null : tmp1_safe_receiver[newMode.m2_1];
    return tmp2_elvis_lhs == null ? new StreamingJsonEncoder(this.p15_1, this.q15_1, newMode, this.s15_1) : tmp2_elvis_lhs;
  };
  protoOf(StreamingJsonEncoder).vi = function (descriptor) {
    if (!(this.r15_1.q17_1 === Char$__init__impl__fq95zl(0))) {
      this.p15_1.q13();
      this.p15_1.s13();
      this.p15_1.u13(this.r15_1.q17_1);
    }
  };
  protoOf(StreamingJsonEncoder).nj = function (descriptor, index) {
    switch (this.r15_1.m2_1) {
      case 1:
        if (!this.p15_1.o13_1) {
          this.p15_1.u13(Char$__init__impl__fq95zl(44));
        }

        this.p15_1.r13();
        break;
      case 2:
        if (!this.p15_1.o13_1) {
          var tmp;
          if ((index % 2 | 0) === 0) {
            this.p15_1.u13(Char$__init__impl__fq95zl(44));
            this.p15_1.r13();
            tmp = true;
          } else {
            this.p15_1.u13(Char$__init__impl__fq95zl(58));
            this.p15_1.t13();
            tmp = false;
          }
          this.v15_1 = tmp;
        } else {
          this.v15_1 = true;
          this.p15_1.r13();
        }

        break;
      case 3:
        if (index === 0)
          this.v15_1 = true;
        if (index === 1) {
          this.p15_1.u13(Char$__init__impl__fq95zl(44));
          this.p15_1.t13();
          this.v15_1 = false;
        }

        break;
      default:
        if (!this.p15_1.o13_1) {
          this.p15_1.u13(Char$__init__impl__fq95zl(44));
        }

        this.p15_1.r13();
        this.yj(getJsonElementName(descriptor, this.q15_1, index));
        this.p15_1.u13(Char$__init__impl__fq95zl(58));
        this.p15_1.t13();
        break;
    }
    return true;
  };
  protoOf(StreamingJsonEncoder).nk = function (descriptor, index, serializer, value) {
    if (!(value == null) || this.u15_1.j11_1) {
      protoOf(AbstractEncoder).nk.call(this, descriptor, index, serializer, value);
    }
  };
  protoOf(StreamingJsonEncoder).ak = function (descriptor) {
    var tmp;
    if (get_isUnsignedNumber(descriptor)) {
      // Inline function 'kotlinx.serialization.json.internal.StreamingJsonEncoder.composerAs' call
      var tmp_0;
      if (this.p15_1 instanceof ComposerForUnsignedNumbers) {
        tmp_0 = this.p15_1;
      } else {
        var tmp0 = this.p15_1.n13_1;
        var p1 = this.v15_1;
        tmp_0 = new ComposerForUnsignedNumbers(tmp0, p1);
      }
      var tmp$ret$0 = tmp_0;
      tmp = new StreamingJsonEncoder(tmp$ret$0, this.q15_1, this.r15_1, null);
    } else if (get_isUnquotedLiteral(descriptor)) {
      // Inline function 'kotlinx.serialization.json.internal.StreamingJsonEncoder.composerAs' call
      var tmp_1;
      if (this.p15_1 instanceof ComposerForUnquotedLiterals) {
        tmp_1 = this.p15_1;
      } else {
        var tmp0_0 = this.p15_1.n13_1;
        var p1_0 = this.v15_1;
        tmp_1 = new ComposerForUnquotedLiterals(tmp0_0, p1_0);
      }
      var tmp$ret$2 = tmp_1;
      tmp = new StreamingJsonEncoder(tmp$ret$2, this.q15_1, this.r15_1, null);
    } else if (!(this.w15_1 == null)) {
      // Inline function 'kotlin.apply' call
      this.x15_1 = descriptor.xg();
      tmp = this;
    } else {
      tmp = protoOf(AbstractEncoder).ak.call(this, descriptor);
    }
    return tmp;
  };
  protoOf(StreamingJsonEncoder).pj = function () {
    this.p15_1.w13('null');
  };
  protoOf(StreamingJsonEncoder).qj = function (value) {
    if (this.v15_1) {
      this.yj(value.toString());
    } else {
      this.p15_1.f14(value);
    }
  };
  protoOf(StreamingJsonEncoder).rj = function (value) {
    if (this.v15_1) {
      this.yj(value.toString());
    } else {
      this.p15_1.a14(value);
    }
  };
  protoOf(StreamingJsonEncoder).sj = function (value) {
    if (this.v15_1) {
      this.yj(value.toString());
    } else {
      this.p15_1.c14(value);
    }
  };
  protoOf(StreamingJsonEncoder).tj = function (value) {
    if (this.v15_1) {
      this.yj(value.toString());
    } else {
      this.p15_1.d14(value);
    }
  };
  protoOf(StreamingJsonEncoder).uj = function (value) {
    if (this.v15_1) {
      this.yj(value.toString());
    } else {
      this.p15_1.e14(value);
    }
  };
  protoOf(StreamingJsonEncoder).vj = function (value) {
    if (this.v15_1) {
      this.yj(value.toString());
    } else {
      this.p15_1.y13(value);
    }
    if (!this.u15_1.o11_1 && !isFinite(value)) {
      throw InvalidFloatingPointEncoded(value);
    }
  };
  protoOf(StreamingJsonEncoder).wj = function (value) {
    if (this.v15_1) {
      this.yj(value.toString());
    } else {
      this.p15_1.z13(value);
    }
    if (!this.u15_1.o11_1 && !isFinite_0(value)) {
      throw InvalidFloatingPointEncoded(value);
    }
  };
  protoOf(StreamingJsonEncoder).xj = function (value) {
    this.yj(toString_1(value));
  };
  protoOf(StreamingJsonEncoder).yj = function (value) {
    return this.p15_1.g14(value);
  };
  protoOf(StreamingJsonEncoder).zj = function (enumDescriptor, index) {
    this.yj(enumDescriptor.ch(index));
  };
  function get_isUnsignedNumber(_this__u8e3s4) {
    _init_properties_StreamingJsonEncoder_kt__pn1bsi();
    return _this__u8e3s4.zg() && get_unsignedNumberDescriptors().x1(_this__u8e3s4);
  }
  function get_isUnquotedLiteral(_this__u8e3s4) {
    _init_properties_StreamingJsonEncoder_kt__pn1bsi();
    return _this__u8e3s4.zg() && equals(_this__u8e3s4, get_jsonUnquotedLiteralDescriptor());
  }
  var properties_initialized_StreamingJsonEncoder_kt_6ifwwk;
  function _init_properties_StreamingJsonEncoder_kt__pn1bsi() {
    var state = properties_initialized_StreamingJsonEncoder_kt_6ifwwk;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_StreamingJsonEncoder_kt_6ifwwk = 0;
    try {
      unsignedNumberDescriptors = setOf([serializer_1(UInt$Companion$getInstance()).sf(), serializer_0(ULong$Companion$getInstance()).sf(), serializer_2(UByte$Companion$getInstance()).sf(), serializer_3(UShort$Companion$getInstance()).sf()]);
    } catch ($p) {
      var reason = $p;
      properties_initialized_StreamingJsonEncoder_kt_6ifwwk = 2;
      staticInitializationFailure(reason);
    }
  }
  function get_ESCAPE_STRINGS() {
    _init_properties_StringOps_kt__fcy1db();
    return ESCAPE_STRINGS;
  }
  var ESCAPE_STRINGS;
  var ESCAPE_MARKERS;
  function toHexChar(i) {
    _init_properties_StringOps_kt__fcy1db();
    var d = i & 15;
    var tmp;
    if (d < 10) {
      // Inline function 'kotlin.code' call
      var this_0 = Char$__init__impl__fq95zl(48);
      var tmp$ret$0 = Char$toInt_impl_972ymf(this_0);
      tmp = numberToChar(d + tmp$ret$0 | 0);
    } else {
      var tmp_0 = d - 10 | 0;
      // Inline function 'kotlin.code' call
      var this_1 = Char$__init__impl__fq95zl(97);
      var tmp$ret$1 = Char$toInt_impl_972ymf(this_1);
      tmp = numberToChar(tmp_0 + tmp$ret$1 | 0);
    }
    return tmp;
  }
  function printQuoted(_this__u8e3s4, value) {
    _init_properties_StringOps_kt__fcy1db();
    _this__u8e3s4.s(Char$__init__impl__fq95zl(34));
    var lastPos = 0;
    var inductionVariable = 0;
    var last = value.length;
    if (inductionVariable < last)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        // Inline function 'kotlin.code' call
        var this_0 = charCodeAt(value, i);
        var c = Char$toInt_impl_972ymf(this_0);
        if (c < get_ESCAPE_STRINGS().length && !(get_ESCAPE_STRINGS()[c] == null)) {
          _this__u8e3s4.n9(value, lastPos, i);
          _this__u8e3s4.q(get_ESCAPE_STRINGS()[c]);
          lastPos = i + 1 | 0;
        }
      }
       while (inductionVariable < last);
    if (!(lastPos === 0)) {
      _this__u8e3s4.n9(value, lastPos, value.length);
    } else {
      _this__u8e3s4.q(value);
    }
    _this__u8e3s4.s(Char$__init__impl__fq95zl(34));
  }
  function toBooleanStrictOrNull_0(_this__u8e3s4) {
    _init_properties_StringOps_kt__fcy1db();
    return equals_0(_this__u8e3s4, 'true', true) ? true : equals_0(_this__u8e3s4, 'false', true) ? false : null;
  }
  var properties_initialized_StringOps_kt_wzaea7;
  function _init_properties_StringOps_kt__fcy1db() {
    var state = properties_initialized_StringOps_kt_wzaea7;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_StringOps_kt_wzaea7 = 0;
    try {
      // Inline function 'kotlin.arrayOfNulls' call
      // Inline function 'kotlin.apply' call
      var this_0 = Array(93);
      var inductionVariable = 0;
      if (inductionVariable <= 31)
        do {
          var c = inductionVariable;
          inductionVariable = inductionVariable + 1 | 0;
          var c1 = toHexChar(c >> 12);
          var c2 = toHexChar(c >> 8);
          var c3 = toHexChar(c >> 4);
          var c4 = toHexChar(c);
          this_0[c] = '\\u' + toString_1(c1) + toString_1(c2) + toString_1(c3) + toString_1(c4);
        }
         while (inductionVariable <= 31);
      // Inline function 'kotlin.code' call
      var this_1 = Char$__init__impl__fq95zl(34);
      this_0[Char$toInt_impl_972ymf(this_1)] = '\\"';
      // Inline function 'kotlin.code' call
      var this_2 = Char$__init__impl__fq95zl(92);
      this_0[Char$toInt_impl_972ymf(this_2)] = '\\\\';
      // Inline function 'kotlin.code' call
      var this_3 = Char$__init__impl__fq95zl(9);
      this_0[Char$toInt_impl_972ymf(this_3)] = '\\t';
      // Inline function 'kotlin.code' call
      var this_4 = Char$__init__impl__fq95zl(8);
      this_0[Char$toInt_impl_972ymf(this_4)] = '\\b';
      // Inline function 'kotlin.code' call
      var this_5 = Char$__init__impl__fq95zl(10);
      this_0[Char$toInt_impl_972ymf(this_5)] = '\\n';
      // Inline function 'kotlin.code' call
      var this_6 = Char$__init__impl__fq95zl(13);
      this_0[Char$toInt_impl_972ymf(this_6)] = '\\r';
      this_0[12] = '\\f';
      ESCAPE_STRINGS = this_0;
      // Inline function 'kotlin.apply' call
      var this_7 = new Int8Array(128);
      var inductionVariable_0 = 0;
      if (inductionVariable_0 <= 31)
        do {
          var c_0 = inductionVariable_0;
          inductionVariable_0 = inductionVariable_0 + 1 | 0;
          this_7[c_0] = 1;
        }
         while (inductionVariable_0 <= 31);
      // Inline function 'kotlin.code' call
      var this_8 = Char$__init__impl__fq95zl(34);
      var tmp = Char$toInt_impl_972ymf(this_8);
      // Inline function 'kotlin.code' call
      var this_9 = Char$__init__impl__fq95zl(34);
      var tmp$ret$3 = Char$toInt_impl_972ymf(this_9);
      this_7[tmp] = toByte(tmp$ret$3);
      // Inline function 'kotlin.code' call
      var this_10 = Char$__init__impl__fq95zl(92);
      var tmp_0 = Char$toInt_impl_972ymf(this_10);
      // Inline function 'kotlin.code' call
      var this_11 = Char$__init__impl__fq95zl(92);
      var tmp$ret$5 = Char$toInt_impl_972ymf(this_11);
      this_7[tmp_0] = toByte(tmp$ret$5);
      // Inline function 'kotlin.code' call
      var this_12 = Char$__init__impl__fq95zl(9);
      var tmp_1 = Char$toInt_impl_972ymf(this_12);
      // Inline function 'kotlin.code' call
      var this_13 = Char$__init__impl__fq95zl(116);
      var tmp$ret$7 = Char$toInt_impl_972ymf(this_13);
      this_7[tmp_1] = toByte(tmp$ret$7);
      // Inline function 'kotlin.code' call
      var this_14 = Char$__init__impl__fq95zl(8);
      var tmp_2 = Char$toInt_impl_972ymf(this_14);
      // Inline function 'kotlin.code' call
      var this_15 = Char$__init__impl__fq95zl(98);
      var tmp$ret$9 = Char$toInt_impl_972ymf(this_15);
      this_7[tmp_2] = toByte(tmp$ret$9);
      // Inline function 'kotlin.code' call
      var this_16 = Char$__init__impl__fq95zl(10);
      var tmp_3 = Char$toInt_impl_972ymf(this_16);
      // Inline function 'kotlin.code' call
      var this_17 = Char$__init__impl__fq95zl(110);
      var tmp$ret$11 = Char$toInt_impl_972ymf(this_17);
      this_7[tmp_3] = toByte(tmp$ret$11);
      // Inline function 'kotlin.code' call
      var this_18 = Char$__init__impl__fq95zl(13);
      var tmp_4 = Char$toInt_impl_972ymf(this_18);
      // Inline function 'kotlin.code' call
      var this_19 = Char$__init__impl__fq95zl(114);
      var tmp$ret$13 = Char$toInt_impl_972ymf(this_19);
      this_7[tmp_4] = toByte(tmp$ret$13);
      // Inline function 'kotlin.code' call
      var this_20 = Char$__init__impl__fq95zl(102);
      var tmp$ret$14 = Char$toInt_impl_972ymf(this_20);
      this_7[12] = toByte(tmp$ret$14);
      ESCAPE_MARKERS = this_7;
    } catch ($p) {
      var reason = $p;
      properties_initialized_StringOps_kt_wzaea7 = 2;
      staticInitializationFailure(reason);
    }
  }
  function readJson(json, element, deserializer, previousDecoder) {
    previousDecoder = previousDecoder === VOID ? null : previousDecoder;
    var tmp0_safe_receiver = !(previousDecoder == null) && isInterface(previousDecoder, PolymorphicJsonDecoder) ? previousDecoder : null;
    var discriminator = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.s17();
    var tmp;
    if (element instanceof JsonObject) {
      tmp = new JsonTreeDecoder(json, element, deserializer.sf(), discriminator);
    } else {
      if (element instanceof JsonArray) {
        tmp = new JsonTreeListDecoder(json, element);
      } else {
        var tmp_0;
        if (element instanceof JsonLiteral) {
          tmp_0 = true;
        } else {
          tmp_0 = equals(element, JsonNull$getInstance());
        }
        if (tmp_0) {
          tmp = new JsonPrimitiveDecoder(json, element instanceof JsonPrimitive ? element : THROW_CCE());
        } else {
          noWhenBranchMatchedException();
        }
      }
    }
    var input = tmp;
    return input.ti(deserializer);
  }
  function readPolymorphicJson(_this__u8e3s4, discriminator, element, deserializer) {
    var descriptor = deserializer.sf();
    return (new JsonTreeDecoder(_this__u8e3s4, element, descriptor, discriminator, descriptor)).ti(deserializer);
  }
  var AbstractJsonTreeDecoder$static_init_state;
  function AbstractJsonTreeDecoder$static_init() {
    var state = AbstractJsonTreeDecoder$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(AbstractJsonTreeDecoder);
    }
    AbstractJsonTreeDecoder$static_init_state = 0;
    try {
      NamedValueDecoder$static_init();
    } catch ($p) {
      var reason = $p;
      AbstractJsonTreeDecoder$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function AbstractJsonTreeDecoder$unparsedPrimitive($this, literal, primitive, tag) {
    var type = startsWith(primitive, 'i') ? 'an ' + primitive : 'a ' + primitive;
    var tmp2 = "Failed to parse literal '" + literal.toString() + "' as " + type + ' value';
    // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
    var path = $this.q18(tag);
    var tmp;
    if ($this.x11().mz_1.v11_1) {
      var tmp$ret$3 = toString($this.r18());
      tmp = toString(minify(tmp$ret$3));
    } else {
      tmp = null;
    }
    var inputValue = tmp;
    throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, path, null, inputValue), tmp2, -1, path, inputValue, null);
  }
  function AbstractJsonTreeDecoder(json, value, polymorphicDiscriminator) {
    polymorphicDiscriminator = polymorphicDiscriminator === VOID ? null : polymorphicDiscriminator;
    AbstractJsonTreeDecoder$static_init();
    NamedValueDecoder.call(this);
    this.m18_1 = json;
    this.n18_1 = value;
    this.o18_1 = polymorphicDiscriminator;
    this.p18_1 = this.x11().mz_1;
  }
  protoOf(AbstractJsonTreeDecoder).x11 = function () {
    return this.m18_1;
  };
  protoOf(AbstractJsonTreeDecoder).a2 = function () {
    return this.n18_1;
  };
  protoOf(AbstractJsonTreeDecoder).jj = function () {
    return this.x11().jj();
  };
  protoOf(AbstractJsonTreeDecoder).s17 = function () {
    return this.o18_1;
  };
  protoOf(AbstractJsonTreeDecoder).r18 = function () {
    var tmp0_safe_receiver = this.tw();
    var tmp;
    if (tmp0_safe_receiver == null) {
      tmp = null;
    } else {
      // Inline function 'kotlin.let' call
      tmp = this.s18(tmp0_safe_receiver);
    }
    var tmp1_elvis_lhs = tmp;
    return tmp1_elvis_lhs == null ? this.a2() : tmp1_elvis_lhs;
  };
  protoOf(AbstractJsonTreeDecoder).q18 = function (currentTag) {
    return this.vw() + ('.' + currentTag);
  };
  protoOf(AbstractJsonTreeDecoder).y11 = function () {
    return this.r18();
  };
  protoOf(AbstractJsonTreeDecoder).ti = function (deserializer) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.decodeSerializableValuePolymorphic' call
      var tmp;
      if (!(deserializer instanceof AbstractPolymorphicSerializer)) {
        tmp = true;
      } else {
        tmp = this.x11().mz_1.m11_1;
      }
      if (tmp) {
        tmp$ret$0 = deserializer.uf(this);
        break $l$block;
      }
      var discriminator = classDiscriminator(deserializer.sf(), this.x11());
      var tmp2 = this.y11();
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var serialName = deserializer.sf().xg();
      if (!(tmp2 instanceof JsonObject)) {
        var tmp2_0 = 'Expected ' + getKClass(JsonObject).o() + ', but had ' + getKClassFromExpression(tmp2).o() + ' as the serialized body of ' + serialName;
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.vw();
        var tmp_0;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$6 = toString(tmp2);
          tmp_0 = toString(minify(tmp$ret$6));
        } else {
          tmp_0 = null;
        }
        var inputValue = tmp_0;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_0, path, null, inputValue), tmp2_0, -1, path, inputValue, null);
      }
      var jsonTree = tmp2;
      var tmp0_safe_receiver = jsonTree.d12(discriminator);
      var tmp1_safe_receiver = tmp0_safe_receiver == null ? null : get_jsonPrimitive(tmp0_safe_receiver);
      var type = tmp1_safe_receiver == null ? null : get_contentOrNull(tmp1_safe_receiver);
      var tmp_1;
      try {
        tmp_1 = findPolymorphicSerializer(deserializer, this, type);
      } catch ($p) {
        if ($p instanceof SerializationException) {
          var it = $p;
          // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
          var shortMessage = ensureNotNull(it.message);
          var tmp_2;
          if (this.x11().mz_1.v11_1) {
            var tmp$ret$10 = jsonTree.toString();
            tmp_2 = toString(minify(tmp$ret$10));
          } else {
            tmp_2 = null;
          }
          var inputValue_0 = tmp_2;
          throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, shortMessage, null, null, inputValue_0), shortMessage, -1, null, inputValue_0, null);
        } else {
          throw $p;
        }
      }
      var tmp_3 = tmp_1;
      var actualSerializer = isInterface(tmp_3, DeserializationStrategy) ? tmp_3 : THROW_CCE();
      tmp$ret$0 = readPolymorphicJson(this.x11(), discriminator, jsonTree, actualSerializer);
    }
    return tmp$ret$0;
  };
  protoOf(AbstractJsonTreeDecoder).uw = function (parentName, childName) {
    return childName;
  };
  protoOf(AbstractJsonTreeDecoder).ui = function (descriptor) {
    var currentObject = this.r18();
    var tmp0_subject = descriptor.yg();
    var tmp;
    var tmp_0;
    if (equals(tmp0_subject, StructureKind$LIST$getInstance())) {
      tmp_0 = true;
    } else {
      tmp_0 = tmp0_subject instanceof PolymorphicKind;
    }
    if (tmp_0) {
      var tmp_1 = this.x11();
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var serialName = descriptor.xg();
      if (!(currentObject instanceof JsonArray)) {
        var tmp2 = 'Expected ' + getKClass(JsonArray).o() + ', but had ' + getKClassFromExpression(currentObject).o() + ' as the serialized body of ' + serialName;
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.vw();
        var tmp_2;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$6 = toString(currentObject);
          tmp_2 = toString(minify(tmp$ret$6));
        } else {
          tmp_2 = null;
        }
        var inputValue = tmp_2;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, path, null, inputValue), tmp2, -1, path, inputValue, null);
      }
      tmp = new JsonTreeListDecoder(tmp_1, currentObject);
    } else {
      if (equals(tmp0_subject, StructureKind$MAP$getInstance())) {
        // Inline function 'kotlinx.serialization.json.internal.selectMapMode' call
        var this_0 = this.x11();
        var keyDescriptor = carrierDescriptor(descriptor.fh(0), this_0.jj());
        var keyKind = keyDescriptor.yg();
        var tmp_3;
        var tmp_4;
        if (keyKind instanceof PrimitiveKind) {
          tmp_4 = true;
        } else {
          tmp_4 = equals(keyKind, SerialKind$ENUM$getInstance());
        }
        if (tmp_4) {
          var tmp_5 = this.x11();
          // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
          // Inline function 'kotlinx.serialization.json.internal.cast' call
          var serialName_0 = descriptor.xg();
          if (!(currentObject instanceof JsonObject)) {
            var tmp2_0 = 'Expected ' + getKClass(JsonObject).o() + ', but had ' + getKClassFromExpression(currentObject).o() + ' as the serialized body of ' + serialName_0;
            // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
            var path_0 = this.vw();
            var tmp_6;
            if (this.x11().mz_1.v11_1) {
              var tmp$ret$15 = toString(currentObject);
              tmp_6 = toString(minify(tmp$ret$15));
            } else {
              tmp_6 = null;
            }
            var inputValue_0 = tmp_6;
            throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_0, path_0, null, inputValue_0), tmp2_0, -1, path_0, inputValue_0, null);
          }
          tmp_3 = new JsonTreeMapDecoder(tmp_5, currentObject, descriptor);
        } else {
          if (this_0.mz_1.h11_1) {
            var tmp_7 = this.x11();
            // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
            // Inline function 'kotlinx.serialization.json.internal.cast' call
            var serialName_1 = descriptor.xg();
            if (!(currentObject instanceof JsonArray)) {
              var tmp2_1 = 'Expected ' + getKClass(JsonArray).o() + ', but had ' + getKClassFromExpression(currentObject).o() + ' as the serialized body of ' + serialName_1;
              // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
              var path_1 = this.vw();
              var tmp_8;
              if (this.x11().mz_1.v11_1) {
                var tmp$ret$23 = toString(currentObject);
                tmp_8 = toString(minify(tmp$ret$23));
              } else {
                tmp_8 = null;
              }
              var inputValue_1 = tmp_8;
              throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_1, path_1, null, inputValue_1), tmp2_1, -1, path_1, inputValue_1, null);
            }
            tmp_3 = new JsonTreeListDecoder(tmp_7, currentObject);
          } else {
            throw InvalidKeyKindException(keyDescriptor);
          }
        }
        tmp = tmp_3;
      } else {
        var tmp_9 = this.x11();
        // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
        // Inline function 'kotlinx.serialization.json.internal.cast' call
        var serialName_2 = descriptor.xg();
        if (!(currentObject instanceof JsonObject)) {
          var tmp2_2 = 'Expected ' + getKClass(JsonObject).o() + ', but had ' + getKClassFromExpression(currentObject).o() + ' as the serialized body of ' + serialName_2;
          // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
          var path_2 = this.vw();
          var tmp_10;
          if (this.x11().mz_1.v11_1) {
            var tmp$ret$30 = toString(currentObject);
            tmp_10 = toString(minify(tmp$ret$30));
          } else {
            tmp_10 = null;
          }
          var inputValue_2 = tmp_10;
          throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_2, path_2, null, inputValue_2), tmp2_2, -1, path_2, inputValue_2, null);
        }
        tmp = new JsonTreeDecoder(tmp_9, currentObject, descriptor, this.o18_1);
      }
    }
    return tmp;
  };
  protoOf(AbstractJsonTreeDecoder).vi = function (descriptor) {
  };
  protoOf(AbstractJsonTreeDecoder).fi = function () {
    return !(this.r18() instanceof JsonNull);
  };
  protoOf(AbstractJsonTreeDecoder).t18 = function (tag, enumDescriptor) {
    var tmp = this.x11();
    // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.getPrimitiveValue' call
    var tmp2 = this.s18(tag);
    // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
    // Inline function 'kotlinx.serialization.json.internal.cast' call
    var serialName = enumDescriptor.xg();
    if (!(tmp2 instanceof JsonPrimitive)) {
      var tmp2_0 = 'Expected ' + getKClass(JsonPrimitive).o() + ', but had ' + getKClassFromExpression(tmp2).o() + ' as the serialized body of ' + serialName;
      // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
      var path = this.q18(tag);
      var tmp_0;
      if (this.x11().mz_1.v11_1) {
        var tmp$ret$7 = toString(tmp2);
        tmp_0 = toString(minify(tmp$ret$7));
      } else {
        tmp_0 = null;
      }
      var inputValue = tmp_0;
      throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_0, path, null, inputValue), tmp2_0, -1, path, inputValue, null);
    }
    return getJsonNameIndexOrThrow(enumDescriptor, tmp, tmp2.a12());
  };
  protoOf(AbstractJsonTreeDecoder).hx = function (tag, enumDescriptor) {
    var tmp = ensureNotNull(tag);
    return this.t18(typeof tmp === 'string' ? tmp : THROW_CCE(), enumDescriptor);
  };
  protoOf(AbstractJsonTreeDecoder).u18 = function (tag) {
    return !(this.s18(tag) === JsonNull$getInstance());
  };
  protoOf(AbstractJsonTreeDecoder).xw = function (tag) {
    var tmp = ensureNotNull(tag);
    return this.u18(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(AbstractJsonTreeDecoder).v18 = function (tag) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.getPrimitiveValue' call
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var value = this.s18(tag);
      if (!(value instanceof JsonPrimitive)) {
        var tmp2 = 'Expected ' + getKClass(JsonPrimitive).o() + ', but had ' + getKClassFromExpression(value).o() + ' as the serialized body of ' + 'boolean';
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.q18(tag);
        var tmp;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$7 = toString(value);
          tmp = toString(minify(tmp$ret$7));
        } else {
          tmp = null;
        }
        var inputValue = tmp;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, path, null, inputValue), tmp2, -1, path, inputValue, null);
      }
      var literal = value;
      try {
        var tmp0_elvis_lhs = get_booleanOrNull(literal);
        var tmp_0;
        if (tmp0_elvis_lhs == null) {
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'boolean', tag);
        } else {
          tmp_0 = tmp0_elvis_lhs;
        }
        tmp$ret$0 = tmp_0;
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'boolean', tag);
        } else {
          throw $p;
        }
      }
    }
    return tmp$ret$0;
  };
  protoOf(AbstractJsonTreeDecoder).yw = function (tag) {
    var tmp = ensureNotNull(tag);
    return this.v18(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(AbstractJsonTreeDecoder).w18 = function (tag) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.getPrimitiveValue' call
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var value = this.s18(tag);
      if (!(value instanceof JsonPrimitive)) {
        var tmp2 = 'Expected ' + getKClass(JsonPrimitive).o() + ', but had ' + getKClassFromExpression(value).o() + ' as the serialized body of ' + 'byte';
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.q18(tag);
        var tmp;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$7 = toString(value);
          tmp = toString(minify(tmp$ret$7));
        } else {
          tmp = null;
        }
        var inputValue = tmp;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, path, null, inputValue), tmp2, -1, path, inputValue, null);
      }
      var literal = value;
      try {
        var result = parseLongImpl(literal);
        var tmp_0;
        // Inline function 'kotlin.ranges.contains' call
        var this_0 = numberRangeToNumber(-128, 127);
        if (contains(isInterface(this_0, ClosedRange) ? this_0 : THROW_CCE(), result)) {
          tmp_0 = convertToByte(result);
        } else {
          tmp_0 = null;
        }
        var tmp0_elvis_lhs = tmp_0;
        var tmp_1;
        if (tmp0_elvis_lhs == null) {
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'byte', tag);
        } else {
          tmp_1 = tmp0_elvis_lhs;
        }
        tmp$ret$0 = tmp_1;
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'byte', tag);
        } else {
          throw $p;
        }
      }
    }
    return tmp$ret$0;
  };
  protoOf(AbstractJsonTreeDecoder).zw = function (tag) {
    var tmp = ensureNotNull(tag);
    return this.w18(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(AbstractJsonTreeDecoder).x18 = function (tag) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.getPrimitiveValue' call
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var value = this.s18(tag);
      if (!(value instanceof JsonPrimitive)) {
        var tmp2 = 'Expected ' + getKClass(JsonPrimitive).o() + ', but had ' + getKClassFromExpression(value).o() + ' as the serialized body of ' + 'short';
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.q18(tag);
        var tmp;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$7 = toString(value);
          tmp = toString(minify(tmp$ret$7));
        } else {
          tmp = null;
        }
        var inputValue = tmp;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, path, null, inputValue), tmp2, -1, path, inputValue, null);
      }
      var literal = value;
      try {
        var result = parseLongImpl(literal);
        var tmp_0;
        // Inline function 'kotlin.ranges.contains' call
        var this_0 = numberRangeToNumber(-32768, 32767);
        if (contains(isInterface(this_0, ClosedRange) ? this_0 : THROW_CCE(), result)) {
          tmp_0 = convertToShort(result);
        } else {
          tmp_0 = null;
        }
        var tmp0_elvis_lhs = tmp_0;
        var tmp_1;
        if (tmp0_elvis_lhs == null) {
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'short', tag);
        } else {
          tmp_1 = tmp0_elvis_lhs;
        }
        tmp$ret$0 = tmp_1;
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'short', tag);
        } else {
          throw $p;
        }
      }
    }
    return tmp$ret$0;
  };
  protoOf(AbstractJsonTreeDecoder).ax = function (tag) {
    var tmp = ensureNotNull(tag);
    return this.x18(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(AbstractJsonTreeDecoder).y18 = function (tag) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.getPrimitiveValue' call
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var value = this.s18(tag);
      if (!(value instanceof JsonPrimitive)) {
        var tmp2 = 'Expected ' + getKClass(JsonPrimitive).o() + ', but had ' + getKClassFromExpression(value).o() + ' as the serialized body of ' + 'int';
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.q18(tag);
        var tmp;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$7 = toString(value);
          tmp = toString(minify(tmp$ret$7));
        } else {
          tmp = null;
        }
        var inputValue = tmp;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, path, null, inputValue), tmp2, -1, path, inputValue, null);
      }
      var literal = value;
      try {
        var result = parseLongImpl(literal);
        var tmp_0;
        // Inline function 'kotlin.ranges.contains' call
        var this_0 = numberRangeToNumber(-2147483648, 2147483647);
        if (contains(isInterface(this_0, ClosedRange) ? this_0 : THROW_CCE(), result)) {
          tmp_0 = convertToInt(result);
        } else {
          tmp_0 = null;
        }
        var tmp0_elvis_lhs = tmp_0;
        var tmp_1;
        if (tmp0_elvis_lhs == null) {
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'int', tag);
        } else {
          tmp_1 = tmp0_elvis_lhs;
        }
        tmp$ret$0 = tmp_1;
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'int', tag);
        } else {
          throw $p;
        }
      }
    }
    return tmp$ret$0;
  };
  protoOf(AbstractJsonTreeDecoder).bx = function (tag) {
    var tmp = ensureNotNull(tag);
    return this.y18(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(AbstractJsonTreeDecoder).z18 = function (tag) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.getPrimitiveValue' call
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var value = this.s18(tag);
      if (!(value instanceof JsonPrimitive)) {
        var tmp2 = 'Expected ' + getKClass(JsonPrimitive).o() + ', but had ' + getKClassFromExpression(value).o() + ' as the serialized body of ' + 'long';
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.q18(tag);
        var tmp;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$7 = toString(value);
          tmp = toString(minify(tmp$ret$7));
        } else {
          tmp = null;
        }
        var inputValue = tmp;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, path, null, inputValue), tmp2, -1, path, inputValue, null);
      }
      var literal = value;
      try {
        var tmp0_elvis_lhs = parseLongImpl(literal);
        var tmp_0;
        if (tmp0_elvis_lhs == null) {
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'long', tag);
        } else {
          tmp_0 = tmp0_elvis_lhs;
        }
        tmp$ret$0 = tmp_0;
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'long', tag);
        } else {
          throw $p;
        }
      }
    }
    return tmp$ret$0;
  };
  protoOf(AbstractJsonTreeDecoder).cx = function (tag) {
    var tmp = ensureNotNull(tag);
    return this.z18(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(AbstractJsonTreeDecoder).a19 = function (tag) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.getPrimitiveValue' call
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var value = this.s18(tag);
      if (!(value instanceof JsonPrimitive)) {
        var tmp2 = 'Expected ' + getKClass(JsonPrimitive).o() + ', but had ' + getKClassFromExpression(value).o() + ' as the serialized body of ' + 'float';
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.q18(tag);
        var tmp;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$7 = toString(value);
          tmp = toString(minify(tmp$ret$7));
        } else {
          tmp = null;
        }
        var inputValue = tmp;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, path, null, inputValue), tmp2, -1, path, inputValue, null);
      }
      var literal = value;
      try {
        var tmp0_elvis_lhs = get_float(literal);
        var tmp_0;
        if (tmp0_elvis_lhs == null) {
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'float', tag);
        } else {
          tmp_0 = tmp0_elvis_lhs;
        }
        tmp$ret$0 = tmp_0;
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'float', tag);
        } else {
          throw $p;
        }
      }
    }
    var result = tmp$ret$0;
    var specialFp = this.x11().mz_1.o11_1;
    if (specialFp || isFinite(result))
      return result;
    // Inline function 'kotlinx.serialization.json.internal.InvalidFloatingPointDecoded' call
    var tmp2_0 = access$nonFiniteFpMessage$tJsonExceptionsKt(result, tag);
    // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
    var hint = "It is possible to deserialize them using 'JsonBuilder.allowSpecialFloatingPointValues = true'";
    var tmp_1;
    if (this.x11().mz_1.v11_1) {
      var tmp$ret$13 = toString(this.r18());
      tmp_1 = toString(minify(tmp$ret$13));
    } else {
      tmp_1 = null;
    }
    var inputValue_0 = tmp_1;
    throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_0, null, hint, inputValue_0), tmp2_0, -1, null, inputValue_0, hint);
  };
  protoOf(AbstractJsonTreeDecoder).dx = function (tag) {
    var tmp = ensureNotNull(tag);
    return this.a19(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(AbstractJsonTreeDecoder).b19 = function (tag) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.getPrimitiveValue' call
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var value = this.s18(tag);
      if (!(value instanceof JsonPrimitive)) {
        var tmp2 = 'Expected ' + getKClass(JsonPrimitive).o() + ', but had ' + getKClassFromExpression(value).o() + ' as the serialized body of ' + 'double';
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.q18(tag);
        var tmp;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$7 = toString(value);
          tmp = toString(minify(tmp$ret$7));
        } else {
          tmp = null;
        }
        var inputValue = tmp;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, path, null, inputValue), tmp2, -1, path, inputValue, null);
      }
      var literal = value;
      try {
        var tmp0_elvis_lhs = get_double(literal);
        var tmp_0;
        if (tmp0_elvis_lhs == null) {
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'double', tag);
        } else {
          tmp_0 = tmp0_elvis_lhs;
        }
        tmp$ret$0 = tmp_0;
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'double', tag);
        } else {
          throw $p;
        }
      }
    }
    var result = tmp$ret$0;
    var specialFp = this.x11().mz_1.o11_1;
    if (specialFp || isFinite_0(result))
      return result;
    // Inline function 'kotlinx.serialization.json.internal.InvalidFloatingPointDecoded' call
    var tmp2_0 = access$nonFiniteFpMessage$tJsonExceptionsKt(result, tag);
    // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
    var hint = "It is possible to deserialize them using 'JsonBuilder.allowSpecialFloatingPointValues = true'";
    var tmp_1;
    if (this.x11().mz_1.v11_1) {
      var tmp$ret$13 = toString(this.r18());
      tmp_1 = toString(minify(tmp$ret$13));
    } else {
      tmp_1 = null;
    }
    var inputValue_0 = tmp_1;
    throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_0, null, hint, inputValue_0), tmp2_0, -1, null, inputValue_0, hint);
  };
  protoOf(AbstractJsonTreeDecoder).ex = function (tag) {
    var tmp = ensureNotNull(tag);
    return this.b19(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(AbstractJsonTreeDecoder).c19 = function (tag) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.getPrimitiveValue' call
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var value = this.s18(tag);
      if (!(value instanceof JsonPrimitive)) {
        var tmp2 = 'Expected ' + getKClass(JsonPrimitive).o() + ', but had ' + getKClassFromExpression(value).o() + ' as the serialized body of ' + 'char';
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.q18(tag);
        var tmp;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$7 = toString(value);
          tmp = toString(minify(tmp$ret$7));
        } else {
          tmp = null;
        }
        var inputValue = tmp;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, path, null, inputValue), tmp2, -1, path, inputValue, null);
      }
      var literal = value;
      try {
        var tmp0_elvis_lhs = new Char(single(literal.a12()));
        var tmp_0;
        if (tmp0_elvis_lhs == null) {
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'char', tag);
        } else {
          tmp_0 = tmp0_elvis_lhs;
        }
        tmp$ret$0 = tmp_0.l1_1;
        break $l$block;
      } catch ($p) {
        if ($p instanceof IllegalArgumentException) {
          var e = $p;
          AbstractJsonTreeDecoder$unparsedPrimitive(this, literal, 'char', tag);
        } else {
          throw $p;
        }
      }
    }
    return tmp$ret$0;
  };
  protoOf(AbstractJsonTreeDecoder).fx = function (tag) {
    var tmp = ensureNotNull(tag);
    return this.c19(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(AbstractJsonTreeDecoder).d19 = function (tag) {
    // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
    // Inline function 'kotlinx.serialization.json.internal.cast' call
    var value = this.s18(tag);
    if (!(value instanceof JsonPrimitive)) {
      var tmp2 = 'Expected ' + getKClass(JsonPrimitive).o() + ', but had ' + getKClassFromExpression(value).o() + ' as the serialized body of ' + 'string';
      // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
      var path = this.q18(tag);
      var tmp;
      if (this.x11().mz_1.v11_1) {
        var tmp$ret$6 = toString(value);
        tmp = toString(minify(tmp$ret$6));
      } else {
        tmp = null;
      }
      var inputValue = tmp;
      throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, path, null, inputValue), tmp2, -1, path, inputValue, null);
    }
    var value_0 = value;
    if (!(value_0 instanceof JsonLiteral)) {
      var tmp2_0 = "Expected string value for a non-null key '" + tag + "', got null literal instead";
      var tmp4 = this.q18(tag);
      // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
      var hint = "Use 'coerceInputValues = true' in 'Json {}' builder to coerce nulls if property has a default value.";
      var tmp_0;
      if (this.x11().mz_1.v11_1) {
        var tmp$ret$10 = toString(this.r18());
        tmp_0 = toString(minify(tmp$ret$10));
      } else {
        tmp_0 = null;
      }
      var inputValue_0 = tmp_0;
      throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_0, tmp4, hint, inputValue_0), tmp2_0, -1, tmp4, inputValue_0, hint);
    }
    if (!value_0.h12_1 && !this.x11().mz_1.g11_1) {
      var tmp2_1 = "String literal for value of key '" + tag + "' should be quoted";
      var tmp4_0 = this.q18(tag);
      // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
      var hint_0 = "Use 'isLenient = true' in 'Json {}' builder to accept non-compliant JSON.";
      var tmp_1;
      if (this.x11().mz_1.v11_1) {
        var tmp$ret$14 = toString(this.r18());
        tmp_1 = toString(minify(tmp$ret$14));
      } else {
        tmp_1 = null;
      }
      var inputValue_1 = tmp_1;
      throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_1, tmp4_0, hint_0, inputValue_1), tmp2_1, -1, tmp4_0, inputValue_1, hint_0);
    }
    return value_0.j12_1;
  };
  protoOf(AbstractJsonTreeDecoder).gx = function (tag) {
    var tmp = ensureNotNull(tag);
    return this.d19(typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(AbstractJsonTreeDecoder).e19 = function (tag, inlineDescriptor) {
    var tmp;
    if (get_isUnsignedNumber(inlineDescriptor)) {
      var tmp_0 = this.x11();
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.getPrimitiveValue' call
      var tmp2 = this.s18(tag);
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var serialName = inlineDescriptor.xg();
      if (!(tmp2 instanceof JsonPrimitive)) {
        var tmp2_0 = 'Expected ' + getKClass(JsonPrimitive).o() + ', but had ' + getKClassFromExpression(tmp2).o() + ' as the serialized body of ' + serialName;
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.q18(tag);
        var tmp_1;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$7 = toString(tmp2);
          tmp_1 = toString(minify(tmp$ret$7));
        } else {
          tmp_1 = null;
        }
        var inputValue = tmp_1;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_0, path, null, inputValue), tmp2_0, -1, path, inputValue, null);
      }
      var lexer = StringJsonLexer_0(tmp_0, tmp2.a12());
      tmp = new JsonDecoderForUnsignedTypes(lexer, this.x11());
    } else {
      tmp = protoOf(NamedValueDecoder).ix.call(this, tag, inlineDescriptor);
    }
    return tmp;
  };
  protoOf(AbstractJsonTreeDecoder).ix = function (tag, inlineDescriptor) {
    var tmp = ensureNotNull(tag);
    return this.e19(typeof tmp === 'string' ? tmp : THROW_CCE(), inlineDescriptor);
  };
  protoOf(AbstractJsonTreeDecoder).ri = function (descriptor) {
    return !(this.tw() == null) ? protoOf(NamedValueDecoder).ri.call(this, descriptor) : (new JsonPrimitiveDecoder(this.x11(), this.a2(), this.o18_1)).ri(descriptor);
  };
  var JsonTreeDecoder$static_init_state;
  function JsonTreeDecoder$static_init() {
    var state = JsonTreeDecoder$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(JsonTreeDecoder);
    }
    JsonTreeDecoder$static_init_state = 0;
    try {
      AbstractJsonTreeDecoder$static_init();
    } catch ($p) {
      var reason = $p;
      JsonTreeDecoder$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function JsonTreeDecoder$coerceInputValue($this, descriptor, index, element) {
    var tmp0 = $this.x11();
    var tmp$ret$0;
    $l$block_2: {
      // Inline function 'kotlinx.serialization.json.internal.tryCoerceValue' call
      var isOptional = descriptor.gh(index);
      var elementDescriptor = descriptor.fh(index);
      var tmp;
      if (isOptional && !elementDescriptor.tg()) {
        tmp = element instanceof JsonNull;
      } else {
        tmp = false;
      }
      if (tmp) {
        tmp$ret$0 = true;
        break $l$block_2;
      }
      if (equals(elementDescriptor.yg(), SerialKind$ENUM$getInstance())) {
        var tmp_0;
        if (elementDescriptor.tg()) {
          tmp_0 = element instanceof JsonNull;
        } else {
          tmp_0 = false;
        }
        if (tmp_0) {
          tmp$ret$0 = false;
          break $l$block_2;
        }
        var tmp0_safe_receiver = element instanceof JsonPrimitive ? element : null;
        var tmp0_elvis_lhs = tmp0_safe_receiver == null ? null : get_contentOrNull(tmp0_safe_receiver);
        var tmp_1;
        if (tmp0_elvis_lhs == null) {
          tmp$ret$0 = false;
          break $l$block_2;
        } else {
          tmp_1 = tmp0_elvis_lhs;
        }
        var enumValue = tmp_1;
        var enumIndex = getJsonNameIndex(elementDescriptor, tmp0, enumValue);
        var coerceToNull = !tmp0.mz_1.j11_1 && elementDescriptor.tg();
        if (enumIndex === -3 && (isOptional || coerceToNull)) {
          tmp$ret$0 = true;
          break $l$block_2;
        }
      }
      tmp$ret$0 = false;
    }
    return tmp$ret$0;
  }
  function JsonTreeDecoder$throwUnknownKey($this, key) {
    var tmp2 = "Encountered an unknown key '" + key + "'";
    var tmp4 = $this.vw();
    // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
    var hint = "Use 'ignoreUnknownKeys = true' in 'Json {}' builder or '@JsonIgnoreUnknownKeys' annotation to ignore unknown keys.";
    var tmp;
    if ($this.x11().mz_1.v11_1) {
      var tmp$ret$3 = $this.a2().toString();
      tmp = toString(minify(tmp$ret$3));
    } else {
      tmp = null;
    }
    var inputValue = tmp;
    throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2, tmp4, hint, inputValue), tmp2, -1, tmp4, inputValue, hint);
  }
  function JsonTreeDecoder(json, value, descriptor, polymorphicDiscriminator, polyDescriptor) {
    polymorphicDiscriminator = polymorphicDiscriminator === VOID ? null : polymorphicDiscriminator;
    polyDescriptor = polyDescriptor === VOID ? null : polyDescriptor;
    JsonTreeDecoder$static_init();
    AbstractJsonTreeDecoder.call(this, json, value, polymorphicDiscriminator);
    this.l19_1 = value;
    this.m19_1 = polyDescriptor;
    this.n19_1 = this.a2().g2().t();
    this.o19_1 = this.p18_1.j11_1 ? null : new JsonElementMarker(descriptor);
    this.p19_1 = null;
    this.q19_1 = null;
  }
  protoOf(JsonTreeDecoder).a2 = function () {
    return this.l19_1;
  };
  protoOf(JsonTreeDecoder).lj = function (descriptor) {
    var entries = this.n19_1;
    $l$loop: while (entries.u()) {
      var entry = entries.v();
      var key = entry.z1();
      var index = getJsonNameIndex(descriptor, this.x11(), key);
      if (!(index === -3)) {
        if (this.p18_1.l11_1 && JsonTreeDecoder$coerceInputValue(this, descriptor, index, entry.a2())) {
          continue $l$loop;
        }
        var tmp0_safe_receiver = this.o19_1;
        if (tmp0_safe_receiver == null)
          null;
        else {
          tmp0_safe_receiver.u14(index);
        }
        this.p19_1 = key;
        this.q19_1 = entry.a2();
        return index;
      }
      if (!(key === this.o18_1) && !ignoreUnknownKeys(descriptor, this.x11())) {
        JsonTreeDecoder$throwUnknownKey(this, key);
      }
    }
    var tmp1_safe_receiver = this.o19_1;
    var tmp2_elvis_lhs = tmp1_safe_receiver == null ? null : tmp1_safe_receiver.v14();
    var markerIndex = tmp2_elvis_lhs == null ? -1 : tmp2_elvis_lhs;
    if (!(markerIndex === -1)) {
      this.p19_1 = descriptor.ch(markerIndex);
      this.q19_1 = null;
    }
    return markerIndex;
  };
  protoOf(JsonTreeDecoder).fi = function () {
    var tmp;
    var tmp0_safe_receiver = this.o19_1;
    var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.t14_1;
    if (!(tmp1_elvis_lhs == null ? false : tmp1_elvis_lhs)) {
      tmp = protoOf(AbstractJsonTreeDecoder).fi.call(this);
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(JsonTreeDecoder).pw = function (descriptor, index) {
    var tmp0_elvis_lhs = this.p19_1;
    return tmp0_elvis_lhs == null ? descriptor.ch(index) : tmp0_elvis_lhs;
  };
  protoOf(JsonTreeDecoder).s18 = function (tag) {
    var tmp0_elvis_lhs = this.q19_1;
    return tmp0_elvis_lhs == null ? getValue(this.a2(), tag) : tmp0_elvis_lhs;
  };
  protoOf(JsonTreeDecoder).ui = function (descriptor) {
    if (descriptor === this.m19_1) {
      var tmp = this.x11();
      var tmp2 = this.r18();
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonTreeDecoder.cast' call
      // Inline function 'kotlinx.serialization.json.internal.cast' call
      var serialName = this.m19_1.xg();
      if (!(tmp2 instanceof JsonObject)) {
        var tmp2_0 = 'Expected ' + getKClass(JsonObject).o() + ', but had ' + getKClassFromExpression(tmp2).o() + ' as the serialized body of ' + serialName;
        // Inline function 'kotlinx.serialization.json.internal.decodingExceptionOf' call
        var path = this.vw();
        var tmp_0;
        if (this.x11().mz_1.v11_1) {
          var tmp$ret$6 = toString(tmp2);
          tmp_0 = toString(minify(tmp$ret$6));
        } else {
          tmp_0 = null;
        }
        var inputValue = tmp_0;
        throw new JsonDecodingException(access$formatDecodingException$tJsonExceptionsKt(-1, tmp2_0, path, null, inputValue), tmp2_0, -1, path, inputValue, null);
      }
      return new JsonTreeDecoder(tmp, tmp2, descriptor, this.o18_1, this.m19_1);
    }
    return protoOf(AbstractJsonTreeDecoder).ui.call(this, descriptor);
  };
  var JsonTreeListDecoder$static_init_state;
  function JsonTreeListDecoder$static_init() {
    var state = JsonTreeListDecoder$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(JsonTreeListDecoder);
    }
    JsonTreeListDecoder$static_init_state = 0;
    try {
      AbstractJsonTreeDecoder$static_init();
    } catch ($p) {
      var reason = $p;
      JsonTreeListDecoder$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function JsonTreeListDecoder(json, value) {
    JsonTreeListDecoder$static_init();
    AbstractJsonTreeDecoder.call(this, json, value);
    this.x19_1 = value;
    this.y19_1 = this.x19_1.z();
    this.z19_1 = -1;
  }
  protoOf(JsonTreeListDecoder).a2 = function () {
    return this.x19_1;
  };
  protoOf(JsonTreeListDecoder).pw = function (descriptor, index) {
    return index.toString();
  };
  protoOf(JsonTreeListDecoder).s18 = function (tag) {
    return this.x19_1.a1(toInt(tag));
  };
  protoOf(JsonTreeListDecoder).lj = function (descriptor) {
    while (this.z19_1 < (this.y19_1 - 1 | 0)) {
      this.z19_1 = this.z19_1 + 1 | 0;
      return this.z19_1;
    }
    return -1;
  };
  var JsonPrimitiveDecoder$static_init_state;
  function JsonPrimitiveDecoder$static_init() {
    var state = JsonPrimitiveDecoder$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(JsonPrimitiveDecoder);
    }
    JsonPrimitiveDecoder$static_init_state = 0;
    try {
      AbstractJsonTreeDecoder$static_init();
    } catch ($p) {
      var reason = $p;
      JsonPrimitiveDecoder$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function JsonPrimitiveDecoder(json, value, polymorphicDiscriminator) {
    polymorphicDiscriminator = polymorphicDiscriminator === VOID ? null : polymorphicDiscriminator;
    JsonPrimitiveDecoder$static_init();
    AbstractJsonTreeDecoder.call(this, json, value, polymorphicDiscriminator);
    this.g1a_1 = value;
    this.jx('primitive');
  }
  protoOf(JsonPrimitiveDecoder).a2 = function () {
    return this.g1a_1;
  };
  protoOf(JsonPrimitiveDecoder).lj = function (descriptor) {
    return 0;
  };
  protoOf(JsonPrimitiveDecoder).s18 = function (tag) {
    // Inline function 'kotlin.require' call
    if (!(tag === 'primitive')) {
      var message = "This input can only handle primitives with 'primitive' tag";
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
    }
    return this.g1a_1;
  };
  var JsonTreeMapDecoder$static_init_state;
  function JsonTreeMapDecoder$static_init() {
    var state = JsonTreeMapDecoder$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(JsonTreeMapDecoder);
    }
    JsonTreeMapDecoder$static_init_state = 0;
    try {
      JsonTreeDecoder$static_init();
    } catch ($p) {
      var reason = $p;
      JsonTreeMapDecoder$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function JsonTreeMapDecoder(json, value, descriptor) {
    JsonTreeMapDecoder$static_init();
    JsonTreeDecoder.call(this, json, value, descriptor);
    this.t1a_1 = toList(value.e2());
    this.u1a_1 = imul(this.t1a_1.z(), 2);
    this.v1a_1 = -1;
  }
  protoOf(JsonTreeMapDecoder).pw = function (descriptor, index) {
    var i = index / 2 | 0;
    return this.t1a_1.a1(i);
  };
  protoOf(JsonTreeMapDecoder).lj = function (descriptor) {
    while (this.v1a_1 < (this.u1a_1 - 1 | 0)) {
      this.v1a_1 = this.v1a_1 + 1 | 0;
      return this.v1a_1;
    }
    return -1;
  };
  protoOf(JsonTreeMapDecoder).s18 = function (tag) {
    return (this.v1a_1 % 2 | 0) === 0 ? JsonPrimitive_0(tag) : getValue(this.a2(), tag);
  };
  protoOf(JsonTreeMapDecoder).vi = function (descriptor) {
  };
  function AbstractJsonLexer$appendEscape($this, lastPosition, current) {
    $this.w1a(lastPosition, current);
    return AbstractJsonLexer$appendEsc($this, current + 1 | 0);
  }
  function AbstractJsonLexer$decodedString($this, lastPosition, currentPosition) {
    $this.w1a(lastPosition, currentPosition);
    var result = $this.h10_1.toString();
    $this.h10_1.s9(0);
    return result;
  }
  function AbstractJsonLexer$takePeeked($this) {
    // Inline function 'kotlin.also' call
    var this_0 = ensureNotNull($this.g10_1);
    $this.g10_1 = null;
    return this_0;
  }
  function AbstractJsonLexer$wasUnquotedString($this) {
    return !(charSequenceGet($this.x1a(), $this.e10_1 - 1 | 0) === Char$__init__impl__fq95zl(34));
  }
  function AbstractJsonLexer$appendEsc($this, startPosition) {
    var currentPosition = startPosition;
    currentPosition = $this.y1a(currentPosition);
    if (currentPosition === -1) {
      $this.x14('Expected escape sequence to continue, got EOF');
    }
    var tmp = $this.x1a();
    var _unary__edvuaz = currentPosition;
    currentPosition = _unary__edvuaz + 1 | 0;
    var currentChar = charSequenceGet(tmp, _unary__edvuaz);
    if (currentChar === Char$__init__impl__fq95zl(117)) {
      return AbstractJsonLexer$appendHex($this, $this.x1a(), currentPosition);
    }
    // Inline function 'kotlin.code' call
    var tmp$ret$0 = Char$toInt_impl_972ymf(currentChar);
    var c = escapeToChar(tmp$ret$0);
    if (c === Char$__init__impl__fq95zl(0)) {
      $this.x14("Invalid escaped char '" + toString_1(currentChar) + "'");
    }
    $this.h10_1.s(c);
    return currentPosition;
  }
  function AbstractJsonLexer$appendHex($this, source, startPos) {
    if ((startPos + 4 | 0) >= charSequenceLength(source)) {
      $this.e10_1 = startPos;
      $this.z1a();
      if (($this.e10_1 + 4 | 0) >= charSequenceLength(source)) {
        $this.x14('Unexpected EOF during unicode escape');
      }
      return AbstractJsonLexer$appendHex($this, source, $this.e10_1);
    }
    $this.h10_1.s(numberToChar((((AbstractJsonLexer$fromHexChar($this, source, startPos) << 12) + (AbstractJsonLexer$fromHexChar($this, source, startPos + 1 | 0) << 8) | 0) + (AbstractJsonLexer$fromHexChar($this, source, startPos + 2 | 0) << 4) | 0) + AbstractJsonLexer$fromHexChar($this, source, startPos + 3 | 0) | 0));
    return startPos + 4 | 0;
  }
  function AbstractJsonLexer$fromHexChar($this, source, currentPosition) {
    var character = charSequenceGet(source, currentPosition);
    var tmp;
    if (Char$__init__impl__fq95zl(48) <= character ? character <= Char$__init__impl__fq95zl(57) : false) {
      // Inline function 'kotlin.code' call
      var tmp_0 = Char$toInt_impl_972ymf(character);
      // Inline function 'kotlin.code' call
      var this_0 = Char$__init__impl__fq95zl(48);
      tmp = tmp_0 - Char$toInt_impl_972ymf(this_0) | 0;
    } else if (Char$__init__impl__fq95zl(97) <= character ? character <= Char$__init__impl__fq95zl(102) : false) {
      // Inline function 'kotlin.code' call
      var tmp_1 = Char$toInt_impl_972ymf(character);
      // Inline function 'kotlin.code' call
      var this_1 = Char$__init__impl__fq95zl(97);
      tmp = (tmp_1 - Char$toInt_impl_972ymf(this_1) | 0) + 10 | 0;
    } else if (Char$__init__impl__fq95zl(65) <= character ? character <= Char$__init__impl__fq95zl(70) : false) {
      // Inline function 'kotlin.code' call
      var tmp_2 = Char$toInt_impl_972ymf(character);
      // Inline function 'kotlin.code' call
      var this_2 = Char$__init__impl__fq95zl(65);
      tmp = (tmp_2 - Char$toInt_impl_972ymf(this_2) | 0) + 10 | 0;
    } else {
      $this.x14("Invalid toHexChar char '" + toString_1(character) + "' in unicode escape");
    }
    return tmp;
  }
  function consumeBoolean2($this, start) {
    var current = $this.y1a(start);
    if (current >= charSequenceLength($this.x1a()) || current === -1) {
      $this.x14('EOF');
    }
    var tmp = $this.x1a();
    var _unary__edvuaz = current;
    current = _unary__edvuaz + 1 | 0;
    // Inline function 'kotlin.code' call
    var this_0 = charSequenceGet(tmp, _unary__edvuaz);
    var tmp0_subject = Char$toInt_impl_972ymf(this_0) | 32;
    var tmp_0;
    // Inline function 'kotlin.code' call
    var this_1 = Char$__init__impl__fq95zl(116);
    if (tmp0_subject === Char$toInt_impl_972ymf(this_1)) {
      AbstractJsonLexer$consumeBooleanLiteral($this, 'rue', current);
      tmp_0 = true;
    } else {
      // Inline function 'kotlin.code' call
      var this_2 = Char$__init__impl__fq95zl(102);
      if (tmp0_subject === Char$toInt_impl_972ymf(this_2)) {
        AbstractJsonLexer$consumeBooleanLiteral($this, 'alse', current);
        tmp_0 = false;
      } else {
        $this.x14("Expected valid boolean literal prefix, but had '" + $this.h16() + "'");
      }
    }
    return tmp_0;
  }
  function AbstractJsonLexer$consumeBooleanLiteral($this, literalSuffix, current) {
    if ((charSequenceLength($this.x1a()) - current | 0) < literalSuffix.length) {
      $this.x14('Unexpected end of boolean literal');
    }
    var inductionVariable = 0;
    var last = charSequenceLength(literalSuffix) - 1 | 0;
    if (inductionVariable <= last)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var expected = charCodeAt(literalSuffix, i);
        var actual = charSequenceGet($this.x1a(), current + i | 0);
        // Inline function 'kotlin.code' call
        // Inline function 'kotlin.code' call
        if (!(Char$toInt_impl_972ymf(expected) === (Char$toInt_impl_972ymf(actual) | 32))) {
          $this.x14("Expected valid boolean literal prefix, but had '" + $this.h16() + "'");
        }
      }
       while (inductionVariable <= last);
    $this.e10_1 = current + literalSuffix.length | 0;
  }
  function AbstractJsonLexer$consumeNumericLiteral$calculateExponent(exponentAccumulator, isExponentPositive) {
    switch (isExponentPositive) {
      case false:
        // Inline function 'kotlin.math.pow' call

        var x = -toNumber(exponentAccumulator);
        var tmp = Math.pow(10.0, x);
        break;
      case true:
        // Inline function 'kotlin.math.pow' call

        var x_0 = toNumber(exponentAccumulator);
        tmp = Math.pow(10.0, x_0);
        break;
      default:
        noWhenBranchMatchedException();
        break;
    }
    return tmp;
  }
  function AbstractJsonLexer(configuration) {
    this.d10_1 = configuration;
    this.e10_1 = 0;
    this.f10_1 = new JsonPath(this.d10_1);
    this.g10_1 = null;
    this.h10_1 = StringBuilder$StringBuilder_init_$Create$_0();
  }
  protoOf(AbstractJsonLexer).z1a = function () {
  };
  protoOf(AbstractJsonLexer).x17 = function () {
    var current = this.a1b();
    var source = this.x1a();
    if (current >= charSequenceLength(source) || current === -1)
      return false;
    if (charSequenceGet(source, current) === Char$__init__impl__fq95zl(44)) {
      this.e10_1 = this.e10_1 + 1 | 0;
      return true;
    }
    return false;
  };
  protoOf(AbstractJsonLexer).b1b = function (c) {
    return c === Char$__init__impl__fq95zl(125) || c === Char$__init__impl__fq95zl(93) || (c === Char$__init__impl__fq95zl(58) || c === Char$__init__impl__fq95zl(44)) ? false : true;
  };
  protoOf(AbstractJsonLexer).i10 = function () {
    var nextToken = this.j16();
    if (!(nextToken === 10)) {
      this.x14('Expected EOF after parsing, but had ' + toString_1(charSequenceGet(this.x1a(), this.e10_1 - 1 | 0)) + ' instead');
    }
  };
  protoOf(AbstractJsonLexer).d16 = function (expected) {
    var token = this.j16();
    if (!(token === expected)) {
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.fail' call
      var expected_0 = tokenDescription(expected);
      var position = true && this.e10_1 > 0 ? this.e10_1 - 1 | 0 : this.e10_1;
      var s = this.e10_1 === charSequenceLength(this.x1a()) || position < 0 ? 'EOF' : toString_1(charSequenceGet(this.x1a(), position));
      var tmp$ret$1 = 'Expected ' + expected_0 + ", but had '" + s + "' instead";
      this.x14(tmp$ret$1, position);
    }
    return token;
  };
  protoOf(AbstractJsonLexer).c1b = function (expected) {
    if (this.e10_1 > 0 && expected === Char$__init__impl__fq95zl(34)) {
      var tmp$ret$0;
      $l$block: {
        // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.withPositionRollback' call
        var snapshot = this.e10_1;
        try {
          this.e10_1 = this.e10_1 - 1 | 0;
          tmp$ret$0 = this.h16();
          break $l$block;
        }finally {
          this.e10_1 = snapshot;
        }
      }
      var inputLiteral = tmp$ret$0;
      if (inputLiteral === 'null') {
        this.w14("Expected string literal but 'null' literal was found", this.e10_1 - 1 | 0, "Use 'coerceInputValues = true' in 'Json {}' builder to coerce nulls if property has a default value.");
      }
    }
    // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.fail' call
    var expectedToken = charToTokenClass(expected);
    var expected_0 = tokenDescription(expectedToken);
    var position = true && this.e10_1 > 0 ? this.e10_1 - 1 | 0 : this.e10_1;
    var s = this.e10_1 === charSequenceLength(this.x1a()) || position < 0 ? 'EOF' : toString_1(charSequenceGet(this.x1a(), position));
    var tmp$ret$3 = 'Expected ' + expected_0 + ", but had '" + s + "' instead";
    this.x14(tmp$ret$3, position);
  };
  protoOf(AbstractJsonLexer).e16 = function () {
    var source = this.x1a();
    var cpos = this.e10_1;
    $l$loop_0: while (true) {
      cpos = this.y1a(cpos);
      if (cpos === -1)
        break $l$loop_0;
      var ch = charSequenceGet(source, cpos);
      if (ch === Char$__init__impl__fq95zl(32) || ch === Char$__init__impl__fq95zl(10) || ch === Char$__init__impl__fq95zl(13) || ch === Char$__init__impl__fq95zl(9)) {
        cpos = cpos + 1 | 0;
        continue $l$loop_0;
      }
      this.e10_1 = cpos;
      return charToTokenClass(ch);
    }
    this.e10_1 = cpos;
    return 10;
  };
  protoOf(AbstractJsonLexer).y17 = function (doConsume) {
    var current = this.a1b();
    current = this.y1a(current);
    var len = charSequenceLength(this.x1a()) - current | 0;
    if (len < 4 || current === -1)
      return false;
    var inductionVariable = 0;
    if (inductionVariable <= 3)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        if (!(charCodeAt('null', i) === charSequenceGet(this.x1a(), current + i | 0)))
          return false;
      }
       while (inductionVariable <= 3);
    if (len > 4 && charToTokenClass(charSequenceGet(this.x1a(), current + 4 | 0)) === 0)
      return false;
    if (doConsume) {
      this.e10_1 = current + 4 | 0;
    }
    return true;
  };
  protoOf(AbstractJsonLexer).f18 = function (doConsume, $super) {
    doConsume = doConsume === VOID ? true : doConsume;
    return $super === VOID ? this.y17(doConsume) : $super.y17.call(this, doConsume);
  };
  protoOf(AbstractJsonLexer).z17 = function (isLenient) {
    var token = this.e16();
    var tmp;
    if (isLenient) {
      if (!(token === 1) && !(token === 0))
        return null;
      tmp = this.h16();
    } else {
      if (!(token === 1))
        return null;
      tmp = this.g16();
    }
    var string = tmp;
    this.g10_1 = string;
    return string;
  };
  protoOf(AbstractJsonLexer).d1b = function () {
    this.g10_1 = null;
  };
  protoOf(AbstractJsonLexer).e1b = function (startPos, endPos) {
    // Inline function 'kotlin.text.substring' call
    var this_0 = this.x1a();
    return toString(charSequenceSubSequence(this_0, startPos, endPos));
  };
  protoOf(AbstractJsonLexer).g16 = function () {
    if (!(this.g10_1 == null)) {
      return AbstractJsonLexer$takePeeked(this);
    }
    return this.c18();
  };
  protoOf(AbstractJsonLexer).consumeString2 = function (source, startPosition, current) {
    var currentPosition = current;
    var lastPosition = startPosition;
    var char = charSequenceGet(source, currentPosition);
    var usedAppend = false;
    while (!(char === Char$__init__impl__fq95zl(34))) {
      if (char === Char$__init__impl__fq95zl(92)) {
        usedAppend = true;
        currentPosition = this.y1a(AbstractJsonLexer$appendEscape(this, lastPosition, currentPosition));
        if (currentPosition === -1) {
          this.x14('Unexpected EOF', currentPosition);
        }
        lastPosition = currentPosition;
      } else {
        currentPosition = currentPosition + 1 | 0;
        if (currentPosition >= charSequenceLength(source)) {
          usedAppend = true;
          this.w1a(lastPosition, currentPosition);
          currentPosition = this.y1a(currentPosition);
          if (currentPosition === -1) {
            this.x14('Unexpected EOF', currentPosition);
          }
          lastPosition = currentPosition;
        }
      }
      char = charSequenceGet(source, currentPosition);
    }
    var tmp;
    if (!usedAppend) {
      tmp = this.e1b(lastPosition, currentPosition);
    } else {
      tmp = AbstractJsonLexer$decodedString(this, lastPosition, currentPosition);
    }
    var string = tmp;
    this.e10_1 = currentPosition + 1 | 0;
    return string;
  };
  protoOf(AbstractJsonLexer).d18 = function () {
    var result = this.h16();
    if (result === 'null' && AbstractJsonLexer$wasUnquotedString(this)) {
      this.x14("Unexpected 'null' value instead of string literal");
    }
    return result;
  };
  protoOf(AbstractJsonLexer).h16 = function () {
    if (!(this.g10_1 == null)) {
      return AbstractJsonLexer$takePeeked(this);
    }
    var current = this.a1b();
    if (current >= charSequenceLength(this.x1a()) || current === -1) {
      this.x14('EOF', current);
    }
    var token = charToTokenClass(charSequenceGet(this.x1a(), current));
    if (token === 1) {
      return this.g16();
    }
    if (!(token === 0)) {
      this.x14('Expected beginning of the string, but got ' + toString_1(charSequenceGet(this.x1a(), current)));
    }
    var usedAppend = false;
    while (charToTokenClass(charSequenceGet(this.x1a(), current)) === 0) {
      current = current + 1 | 0;
      if (current >= charSequenceLength(this.x1a())) {
        usedAppend = true;
        this.w1a(this.e10_1, current);
        var eof = this.y1a(current);
        if (eof === -1) {
          this.e10_1 = current;
          return AbstractJsonLexer$decodedString(this, 0, 0);
        } else {
          current = eof;
        }
      }
    }
    var tmp;
    if (!usedAppend) {
      tmp = this.e1b(this.e10_1, current);
    } else {
      tmp = AbstractJsonLexer$decodedString(this, this.e10_1, current);
    }
    var result = tmp;
    this.e10_1 = current;
    return result;
  };
  protoOf(AbstractJsonLexer).w1a = function (fromIndex, toIndex) {
    this.h10_1.n9(this.x1a(), fromIndex, toIndex);
  };
  protoOf(AbstractJsonLexer).b18 = function (allowLenientStrings) {
    // Inline function 'kotlin.collections.mutableListOf' call
    var tokenStack = ArrayList$ArrayList_init_$Create$();
    var lastToken = this.e16();
    if (!(lastToken === 8) && !(lastToken === 6)) {
      this.h16();
      return Unit$instance;
    }
    $l$loop: while (true) {
      lastToken = this.e16();
      if (lastToken === 1) {
        if (allowLenientStrings)
          this.h16();
        else
          this.c18();
        continue $l$loop;
      }
      var tmp0_subject = lastToken;
      if (tmp0_subject === 8 || tmp0_subject === 6) {
        tokenStack.y(lastToken);
      } else if (tmp0_subject === 9) {
        if (!(last(tokenStack) === 8)) {
          this.x14('found ] instead of }');
        }
        removeLast(tokenStack);
      } else if (tmp0_subject === 7) {
        if (!(last(tokenStack) === 6)) {
          this.x14('found } instead of ]');
        }
        removeLast(tokenStack);
      } else if (tmp0_subject === 10) {
        this.x14('Unexpected end of input due to malformed JSON during ignoring unknown keys');
      }
      this.j16();
      if (tokenStack.z() === 0)
        return Unit$instance;
    }
  };
  protoOf(AbstractJsonLexer).toString = function () {
    return "JsonReader(source='" + toString(this.x1a()) + "', currentPosition=" + this.e10_1 + ')';
  };
  protoOf(AbstractJsonLexer).a18 = function (key) {
    var processed = this.e1b(0, this.e10_1);
    var lastIndexOf_0 = lastIndexOf(processed, key);
    this.w14("Encountered an unknown key '" + key + "'", lastIndexOf_0, "Use 'ignoreUnknownKeys = true' in 'Json {}' builder or '@JsonIgnoreUnknownKeys' annotation to ignore unknown keys.");
  };
  protoOf(AbstractJsonLexer).w14 = function (message, position, hint) {
    throw decodingExceptionOf_0(this, message, position, this.f10_1.m15(), hint, this.x1a());
  };
  protoOf(AbstractJsonLexer).x14 = function (message, position, hint, $super) {
    position = position === VOID ? this.e10_1 : position;
    hint = hint === VOID ? null : hint;
    return $super === VOID ? this.w14(message, position, hint) : $super.w14.call(this, message, position, hint);
  };
  protoOf(AbstractJsonLexer).h18 = function () {
    var current = this.a1b();
    current = this.y1a(current);
    if (current >= charSequenceLength(this.x1a()) || current === -1) {
      this.x14('EOF');
    }
    var tmp;
    if (charSequenceGet(this.x1a(), current) === Char$__init__impl__fq95zl(34)) {
      current = current + 1 | 0;
      if (current === charSequenceLength(this.x1a())) {
        this.x14('EOF');
      }
      tmp = true;
    } else {
      tmp = false;
    }
    var hasQuotation = tmp;
    var accumulator = new Long(0, 0);
    var exponentAccumulator = new Long(0, 0);
    var isNegative = false;
    var isExponentPositive = false;
    var hasExponent = false;
    var start = current;
    $l$loop_4: while (!(current === charSequenceLength(this.x1a()))) {
      var ch = charSequenceGet(this.x1a(), current);
      if ((ch === Char$__init__impl__fq95zl(101) || ch === Char$__init__impl__fq95zl(69)) && !hasExponent) {
        if (current === start) {
          this.x14("Unexpected symbol '" + toString_1(ch) + "' in numeric literal", current);
        }
        isExponentPositive = true;
        hasExponent = true;
        current = current + 1 | 0;
        continue $l$loop_4;
      }
      if (ch === Char$__init__impl__fq95zl(45) && hasExponent) {
        if (current === start) {
          this.x14("Unexpected symbol '-' in numeric literal", current);
        }
        isExponentPositive = false;
        current = current + 1 | 0;
        continue $l$loop_4;
      }
      if (ch === Char$__init__impl__fq95zl(43) && hasExponent) {
        if (current === start) {
          this.x14("Unexpected symbol '+' in numeric literal", current);
        }
        isExponentPositive = true;
        current = current + 1 | 0;
        continue $l$loop_4;
      }
      if (ch === Char$__init__impl__fq95zl(45)) {
        if (!(current === start)) {
          this.x14("Unexpected symbol '-' in numeric literal", current);
        }
        isNegative = true;
        current = current + 1 | 0;
        continue $l$loop_4;
      }
      var token = charToTokenClass(ch);
      if (!(token === 0))
        break $l$loop_4;
      current = current + 1 | 0;
      var digit = Char$minus_impl_uffpsb(ch, Char$__init__impl__fq95zl(48));
      if (!(0 <= digit ? digit <= 9 : false)) {
        this.x14("Unexpected symbol '" + toString_1(ch) + "' in numeric literal", current - 1 | 0);
      }
      if (hasExponent) {
        // Inline function 'kotlin.Long.times' call
        var this_0 = exponentAccumulator;
        // Inline function 'kotlin.Long.plus' call
        var this_1 = multiply(this_0, fromInt(10));
        exponentAccumulator = add(this_1, fromInt(digit));
        continue $l$loop_4;
      }
      // Inline function 'kotlin.Long.times' call
      var this_2 = accumulator;
      // Inline function 'kotlin.Long.minus' call
      var this_3 = multiply(this_2, fromInt(10));
      accumulator = subtract(this_3, fromInt(digit));
      if (compare(accumulator, new Long(0, 0)) > 0) {
        this.x14('Numeric value overflow');
      }
    }
    var hasChars = !(current === start);
    if (start === current || (isNegative && start === (current - 1 | 0))) {
      this.x14('Expected numeric literal', current);
    }
    if (hasQuotation) {
      if (!hasChars) {
        this.x14('EOF');
      }
      if (!(charSequenceGet(this.x1a(), current) === Char$__init__impl__fq95zl(34))) {
        this.x14('Expected closing quotation mark', current);
      }
      current = current + 1 | 0;
    }
    this.e10_1 = current;
    if (hasExponent) {
      var doubleAccumulator = toNumber(accumulator) * AbstractJsonLexer$consumeNumericLiteral$calculateExponent(exponentAccumulator, isExponentPositive);
      if (doubleAccumulator > toNumber(new Long(-1, 2147483647)) || doubleAccumulator < toNumber(new Long(0, -2147483648))) {
        this.x14('Numeric value overflow');
      }
      // Inline function 'kotlin.math.floor' call
      if (!(Math.floor(doubleAccumulator) === doubleAccumulator)) {
        this.x14("Can't convert " + doubleAccumulator + ' to Long');
      }
      accumulator = numberToLong(doubleAccumulator);
    }
    var tmp_0;
    if (isNegative) {
      tmp_0 = accumulator;
    } else if (!equalsLong(accumulator, new Long(0, -2147483648))) {
      tmp_0 = negate(accumulator);
    } else {
      this.x14('Numeric value overflow');
    }
    return tmp_0;
  };
  protoOf(AbstractJsonLexer).e12 = function () {
    var result = this.h18();
    var next = this.j16();
    if (!(next === 10)) {
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.fail' call
      var expected = tokenDescription(10);
      var position = true && this.e10_1 > 0 ? this.e10_1 - 1 | 0 : this.e10_1;
      var s = this.e10_1 === charSequenceLength(this.x1a()) || position < 0 ? 'EOF' : toString_1(charSequenceGet(this.x1a(), position));
      var tmp$ret$1 = "Expected input to contain a single valid number, but got '" + s + "' after it";
      this.x14(tmp$ret$1, position);
    }
    return result;
  };
  protoOf(AbstractJsonLexer).g18 = function () {
    var current = this.a1b();
    if (current === charSequenceLength(this.x1a())) {
      this.x14('EOF');
    }
    var tmp;
    if (charSequenceGet(this.x1a(), current) === Char$__init__impl__fq95zl(34)) {
      current = current + 1 | 0;
      tmp = true;
    } else {
      tmp = false;
    }
    var hasQuotation = tmp;
    var result = consumeBoolean2(this, current);
    if (hasQuotation) {
      if (this.e10_1 === charSequenceLength(this.x1a())) {
        this.x14('EOF');
      }
      if (!(charSequenceGet(this.x1a(), this.e10_1) === Char$__init__impl__fq95zl(34))) {
        this.x14('Expected closing quotation mark');
      }
      this.e10_1 = this.e10_1 + 1 | 0;
    }
    return result;
  };
  function charToTokenClass(c) {
    var tmp;
    // Inline function 'kotlin.code' call
    if (Char$toInt_impl_972ymf(c) < 126) {
      // Inline function 'kotlin.code' call
      tmp = CharMappings$getInstance().g1b_1[Char$toInt_impl_972ymf(c)];
    } else {
      tmp = 0;
    }
    return tmp;
  }
  function tokenDescription(token) {
    return token === 1 ? "quotation mark '\"'" : token === 2 ? "string escape sequence '\\'" : token === 4 ? "comma ','" : token === 5 ? "colon ':'" : token === 6 ? "start of the object '{'" : token === 7 ? "end of the object '}'" : token === 8 ? "start of the array '['" : token === 9 ? "end of the array ']'" : token === 10 ? 'end of the input' : token === 127 ? 'invalid token' : 'valid token';
  }
  function escapeToChar(c) {
    return c < 117 ? CharMappings$getInstance().f1b_1[c] : Char$__init__impl__fq95zl(0);
  }
  var CharMappings$instance;
  function CharMappings$getInstance() {
    if (CharMappings$instance == null)
      new CharMappings();
    return CharMappings$instance;
  }
  function CharMappings$initEscape($this) {
    var inductionVariable = 0;
    if (inductionVariable <= 31)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        CharMappings$initC2ESC($this, i, Char$__init__impl__fq95zl(117));
      }
       while (inductionVariable <= 31);
    CharMappings$initC2ESC($this, 8, Char$__init__impl__fq95zl(98));
    CharMappings$initC2ESC($this, 9, Char$__init__impl__fq95zl(116));
    CharMappings$initC2ESC($this, 10, Char$__init__impl__fq95zl(110));
    CharMappings$initC2ESC($this, 12, Char$__init__impl__fq95zl(102));
    CharMappings$initC2ESC($this, 13, Char$__init__impl__fq95zl(114));
    CharMappings$initC2ESC_0($this, Char$__init__impl__fq95zl(47), Char$__init__impl__fq95zl(47));
    CharMappings$initC2ESC_0($this, Char$__init__impl__fq95zl(34), Char$__init__impl__fq95zl(34));
    CharMappings$initC2ESC_0($this, Char$__init__impl__fq95zl(92), Char$__init__impl__fq95zl(92));
  }
  function CharMappings$initCharToToken($this) {
    var inductionVariable = 0;
    if (inductionVariable <= 32)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        CharMappings$initC2TC($this, i, 127);
      }
       while (inductionVariable <= 32);
    CharMappings$initC2TC($this, 9, 3);
    CharMappings$initC2TC($this, 10, 3);
    CharMappings$initC2TC($this, 13, 3);
    CharMappings$initC2TC($this, 32, 3);
    CharMappings$initC2TC_0($this, Char$__init__impl__fq95zl(44), 4);
    CharMappings$initC2TC_0($this, Char$__init__impl__fq95zl(58), 5);
    CharMappings$initC2TC_0($this, Char$__init__impl__fq95zl(123), 6);
    CharMappings$initC2TC_0($this, Char$__init__impl__fq95zl(125), 7);
    CharMappings$initC2TC_0($this, Char$__init__impl__fq95zl(91), 8);
    CharMappings$initC2TC_0($this, Char$__init__impl__fq95zl(93), 9);
    CharMappings$initC2TC_0($this, Char$__init__impl__fq95zl(34), 1);
    CharMappings$initC2TC_0($this, Char$__init__impl__fq95zl(92), 2);
  }
  function CharMappings$initC2ESC($this, c, esc) {
    if (!(esc === Char$__init__impl__fq95zl(117))) {
      // Inline function 'kotlin.code' call
      var tmp$ret$0 = Char$toInt_impl_972ymf(esc);
      $this.f1b_1[tmp$ret$0] = numberToChar(c);
    }
  }
  function CharMappings$initC2ESC_0($this, c, esc) {
    // Inline function 'kotlin.code' call
    var tmp$ret$0 = Char$toInt_impl_972ymf(c);
    return CharMappings$initC2ESC($this, tmp$ret$0, esc);
  }
  function CharMappings$initC2TC($this, c, cl) {
    $this.g1b_1[c] = cl;
  }
  function CharMappings$initC2TC_0($this, c, cl) {
    // Inline function 'kotlin.code' call
    var tmp$ret$0 = Char$toInt_impl_972ymf(c);
    return CharMappings$initC2TC($this, tmp$ret$0, cl);
  }
  function CharMappings() {
    CharMappings$instance = this;
    this.f1b_1 = charArray(117);
    this.g1b_1 = new Int8Array(126);
    CharMappings$initEscape(this);
    CharMappings$initCharToToken(this);
  }
  function StringJsonLexerWithComments(source, configuration) {
    StringJsonLexer.call(this, source, configuration);
  }
  protoOf(StringJsonLexerWithComments).j16 = function () {
    var source = this.x1a();
    var cpos = this.a1b();
    if (cpos >= source.length || cpos === -1)
      return 10;
    this.e10_1 = cpos + 1 | 0;
    return charToTokenClass(charCodeAt(source, cpos));
  };
  protoOf(StringJsonLexerWithComments).f16 = function () {
    var current = this.a1b();
    if (current >= this.x1a().length || current === -1)
      return false;
    return this.b1b(charCodeAt(this.x1a(), current));
  };
  protoOf(StringJsonLexerWithComments).w17 = function (expected) {
    var source = this.x1a();
    var current = this.a1b();
    if (current >= source.length || current === -1) {
      this.e10_1 = -1;
      this.c1b(expected);
    }
    var c = charCodeAt(source, current);
    this.e10_1 = current + 1 | 0;
    if (c === expected)
      return Unit$instance;
    else {
      this.c1b(expected);
    }
  };
  protoOf(StringJsonLexerWithComments).e16 = function () {
    var source = this.x1a();
    var cpos = this.a1b();
    if (cpos >= source.length || cpos === -1)
      return 10;
    this.e10_1 = cpos;
    return charToTokenClass(charCodeAt(source, cpos));
  };
  protoOf(StringJsonLexerWithComments).a1b = function () {
    var current = this.e10_1;
    if (current === -1)
      return current;
    var source = this.x1a();
    $l$loop_1: while (current < source.length) {
      var c = charCodeAt(source, current);
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.isWs' call
      if (c === Char$__init__impl__fq95zl(32) || c === Char$__init__impl__fq95zl(10) || c === Char$__init__impl__fq95zl(13) || c === Char$__init__impl__fq95zl(9)) {
        current = current + 1 | 0;
        continue $l$loop_1;
      }
      if (c === Char$__init__impl__fq95zl(47) && (current + 1 | 0) < source.length) {
        var tmp0_subject = charCodeAt(source, current + 1 | 0);
        if (tmp0_subject === Char$__init__impl__fq95zl(47)) {
          current = indexOf_0(source, Char$__init__impl__fq95zl(10), current + 2 | 0);
          if (current === -1) {
            current = source.length;
          } else {
            current = current + 1 | 0;
          }
          continue $l$loop_1;
        } else if (tmp0_subject === Char$__init__impl__fq95zl(42)) {
          current = indexOf(source, '*/', current + 2 | 0);
          if (current === -1) {
            this.e10_1 = source.length;
            this.x14('Expected end of the block comment: "*/", but had EOF instead');
          } else {
            current = current + 2 | 0;
          }
          continue $l$loop_1;
        }
      }
      break $l$loop_1;
    }
    this.e10_1 = current;
    return current;
  };
  function StringJsonLexer(source, configuration) {
    AbstractJsonLexer.call(this, configuration);
    this.s1b_1 = source;
  }
  protoOf(StringJsonLexer).x1a = function () {
    return this.s1b_1;
  };
  protoOf(StringJsonLexer).y1a = function (position) {
    return position < this.x1a().length ? position : -1;
  };
  protoOf(StringJsonLexer).j16 = function () {
    var source = this.x1a();
    var cpos = this.e10_1;
    $l$loop: while (!(cpos === -1) && cpos < source.length) {
      var _unary__edvuaz = cpos;
      cpos = _unary__edvuaz + 1 | 0;
      var c = charCodeAt(source, _unary__edvuaz);
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.isWs' call
      if (c === Char$__init__impl__fq95zl(32) || c === Char$__init__impl__fq95zl(10) || c === Char$__init__impl__fq95zl(13) || c === Char$__init__impl__fq95zl(9))
        continue $l$loop;
      this.e10_1 = cpos;
      return charToTokenClass(c);
    }
    this.e10_1 = source.length;
    return 10;
  };
  protoOf(StringJsonLexer).f16 = function () {
    var current = this.e10_1;
    if (current === -1)
      return false;
    var source = this.x1a();
    $l$loop: while (current < source.length) {
      var c = charCodeAt(source, current);
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.isWs' call
      if (c === Char$__init__impl__fq95zl(32) || c === Char$__init__impl__fq95zl(10) || c === Char$__init__impl__fq95zl(13) || c === Char$__init__impl__fq95zl(9)) {
        current = current + 1 | 0;
        continue $l$loop;
      }
      this.e10_1 = current;
      return this.b1b(c);
    }
    this.e10_1 = current;
    return false;
  };
  protoOf(StringJsonLexer).a1b = function () {
    var current = this.e10_1;
    if (current === -1)
      return current;
    var source = this.x1a();
    $l$loop: while (current < source.length) {
      var c = charCodeAt(source, current);
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.isWs' call
      if (c === Char$__init__impl__fq95zl(32) || c === Char$__init__impl__fq95zl(10) || c === Char$__init__impl__fq95zl(13) || c === Char$__init__impl__fq95zl(9)) {
        current = current + 1 | 0;
      } else {
        break $l$loop;
      }
    }
    this.e10_1 = current;
    return current;
  };
  protoOf(StringJsonLexer).w17 = function (expected) {
    if (this.e10_1 === -1) {
      this.c1b(expected);
    }
    var source = this.x1a();
    var cpos = this.e10_1;
    $l$loop: while (cpos < source.length) {
      var _unary__edvuaz = cpos;
      cpos = _unary__edvuaz + 1 | 0;
      var c = charCodeAt(source, _unary__edvuaz);
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.isWs' call
      if (c === Char$__init__impl__fq95zl(32) || c === Char$__init__impl__fq95zl(10) || c === Char$__init__impl__fq95zl(13) || c === Char$__init__impl__fq95zl(9))
        continue $l$loop;
      this.e10_1 = cpos;
      if (c === expected)
        return Unit$instance;
      this.c1b(expected);
    }
    this.e10_1 = -1;
    this.c1b(expected);
  };
  protoOf(StringJsonLexer).c18 = function () {
    this.w17(Char$__init__impl__fq95zl(34));
    var current = this.e10_1;
    var closingQuote = indexOf_0(this.x1a(), Char$__init__impl__fq95zl(34), current);
    if (closingQuote === -1) {
      this.h16();
      // Inline function 'kotlinx.serialization.json.internal.AbstractJsonLexer.fail' call
      var expected = tokenDescription(1);
      var position = false && this.e10_1 > 0 ? this.e10_1 - 1 | 0 : this.e10_1;
      var s = this.e10_1 === charSequenceLength(this.x1a()) || position < 0 ? 'EOF' : toString_1(charSequenceGet(this.x1a(), position));
      var tmp$ret$1 = 'Expected ' + expected + ", but had '" + s + "' instead";
      this.x14(tmp$ret$1, position);
    }
    var inductionVariable = current;
    if (inductionVariable < closingQuote)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        if (charCodeAt(this.x1a(), i) === Char$__init__impl__fq95zl(92)) {
          return this.consumeString2(this.x1a(), this.e10_1, i);
        }
      }
       while (inductionVariable < closingQuote);
    this.e10_1 = closingQuote + 1 | 0;
    return substring(this.x1a(), current, closingQuote);
  };
  protoOf(StringJsonLexer).e18 = function (keyToMatch, isLenient) {
    var positionSnapshot = this.e10_1;
    try {
      if (!(this.j16() === 6))
        return null;
      var firstKey = this.z17(isLenient);
      if (!(firstKey === keyToMatch))
        return null;
      this.d1b();
      if (!(this.j16() === 5))
        return null;
      return this.z17(isLenient);
    }finally {
      this.e10_1 = positionSnapshot;
      this.d1b();
    }
  };
  function StringJsonLexer_0(json, source) {
    return !json.mz_1.t11_1 ? new StringJsonLexer(source, json.mz_1) : new StringJsonLexerWithComments(source, json.mz_1);
  }
  function get_schemaCache(_this__u8e3s4) {
    return _this__u8e3s4.oz_1;
  }
  function StringJsonWriter() {
    this.tz_1 = StringBuilder$StringBuilder_init_$Create$(128);
  }
  protoOf(StringJsonWriter).b14 = function (value) {
    this.tz_1.q9(value);
  };
  protoOf(StringJsonWriter).v13 = function (char) {
    this.tz_1.s(char);
  };
  protoOf(StringJsonWriter).x13 = function (text) {
    this.tz_1.q(text);
  };
  protoOf(StringJsonWriter).h14 = function (text) {
    printQuoted(this.tz_1, text);
  };
  protoOf(StringJsonWriter).uz = function () {
    this.tz_1.t9();
  };
  protoOf(StringJsonWriter).toString = function () {
    return this.tz_1.toString();
  };
  function createMapForCache(initialCapacity) {
    return HashMap$HashMap_init_$Create$(initialCapacity);
  }
  //region block: post-declaration
  protoOf(defer$1).tg = get_isNullable;
  protoOf(defer$1).zg = get_isInline;
  protoOf(defer$1).bh = get_annotations;
  defineProp(protoOf(JsonException), 'message', function () {
    return this.e();
  });
  protoOf(JsonSerializersModuleValidator).fz = contextual;
  //endregion
  //region block: init
  Json$static_init_state = 1;
  JsonImpl$static_init_state = 1;
  ClassDiscriminatorMode$static_init_state = 1;
  JsonElement$Companion$instance = new JsonElement$Companion();
  JsonPrimitive$Companion$instance = new JsonPrimitive$Companion();
  JsonObject$Companion$instance = new JsonObject$Companion();
  JsonArray$Companion$instance = new JsonArray$Companion();
  properties_initialized_JsonElement_kt_abxy8s = 1;
  properties_initialized_JsonNamesMap_kt_ljpf42 = 1;
  JsonPath$Tombstone$instance = new JsonPath$Tombstone();
  JsonPath$RedactedKey$instance = new JsonPath$RedactedKey();
  LexerMode$static_init_state = 1;
  StreamingJsonDecoder$static_init_state = 1;
  JsonDecoderForUnsignedTypes$static_init_state = 1;
  properties_initialized_StreamingJsonEncoder_kt_6ifwwk = 1;
  properties_initialized_StringOps_kt_wzaea7 = 1;
  AbstractJsonTreeDecoder$static_init_state = 1;
  JsonTreeDecoder$static_init_state = 1;
  JsonTreeListDecoder$static_init_state = 1;
  JsonPrimitiveDecoder$static_init_state = 1;
  JsonTreeMapDecoder$static_init_state = 1;
  //endregion
  //region block: exports
  _.$_$ = _.$_$ || {};
  _.$_$.a = Json$Default$getInstance;
  _.$_$.b = JsonObject;
  _.$_$.c = JsonPrimitive;
  _.$_$.d = Json_0;
  _.$_$.e = get_intOrNull;
  //endregion
  return _;
}));

//# sourceMappingURL=kotlinx-serialization-kotlinx-serialization-json.js.map
