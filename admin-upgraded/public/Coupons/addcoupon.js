
$(document).ready(function () {
    firebase.firestore().collection('ShopsAgents').orderBy('name').get().then((querySnapshot) => {
        return querySnapshot.docs.map((doc) => {
            return {
                docid: doc.id,
                ...doc.data()
            };
        })
    }).then((AgentUsers) => {
        console.log(AgentUsers);
        $("#coupon-ref-uses").empty();
        $("#coupon-ref-uses").append('<option value="" selected disabled>Select Users</option> ');
        AgentUsers.forEach((data) => {
            $("#coupon-ref-uses").append(`<option data-toggle="${data.flag}" value="${data.name}" data-id="${data.docid}" data-code="${data.code}">${data.name}</option>`);
        })
    })
});

$("#coupon-ref-uses").on('change', function () {
    var selected = $(this).find('option:selected');
    var id = selected.data('id');
    var code = selected.data('code');
    var flag = selected.data('toggle');
    console.log(flag)
    document.getElementById('coupon-code').value = code;
    document.getElementById("coupon-refferal-toggle").checked = flag;
    document.getElementById('createCoupon').disabled = false;
    $("#valueToogleFlag").html(`${flag}`);
});

$("#coupon-refferal-toggle").on('change', function () {
    console.log($(this).is(':checked'));
    if ($(this).is(':checked')) {
        $("#valueToogleFlag").html(`${$(this).is(':checked')}`);
    } else {
        $("#valueToogleFlag").html(`${$(this).is(':checked')}`);
    }
})


function changeCouponSubType(bid) {
    var couponSubType = document.getElementById(bid);
    resetOnlyToggleThings();
    if (couponSubType.value === 'FREE') {
        document.getElementById('refferal-toggle').classList.add('d-none');
        document.getElementById('refferal-offer').classList.add('d-none');
        document.getElementById('refferal-users').classList.add('d-none');
        document.getElementById('seasonal-expiredate').classList.add('d-none');
        document.getElementById('seasonal-offer').classList.add('d-none');
        document.getElementById('free-limit').classList.remove('d-none');
        document.getElementById('free-offer').classList.remove('d-none');
    } else if (couponSubType.value === 'seasonal') {
        document.getElementById('refferal-toggle').classList.add('d-none');
        document.getElementById('refferal-offer').classList.add('d-none');
        document.getElementById('refferal-users').classList.add('d-none');
        document.getElementById('free-limit').classList.add('d-none');
        document.getElementById('free-offer').classList.add('d-none');
        document.getElementById('seasonal-expiredate').classList.remove('d-none');
        document.getElementById('seasonal-offer').classList.remove('d-none');
    } else {
        document.getElementById('refferal-toggle').classList.remove('d-none');
        document.getElementById('refferal-offer').classList.remove('d-none');
        document.getElementById('refferal-users').classList.remove('d-none');
        document.getElementById('free-limit').classList.add('d-none');
        document.getElementById('free-offer').classList.add('d-none');
        document.getElementById('seasonal-expiredate').classList.add('d-none');
        document.getElementById('seasonal-offer').classList.add('d-none');
    }
    
    document.getElementById('coupon-code').value = '';

}

var SubCat = {
    sat: [
        'FREE',
        'seasonal'
    ],
    shop: [
        'seasonal',
        'referral'
    ]
}

$("#coupon-type").on('change', function () {
    console.log($(this).val());
    resetOnlyToggleThings();
    document.getElementById('coupon-subtype').disabled = false;
    $("#coupon-subtype").empty('');
    $("#coupon-subtype").append(`<option value="" selected disabled>Select Sub Type</option>`);
    SubCat[$(this).val()].forEach((name) => {
        $("#coupon-subtype").append(`<option value="${name}">${name}</option>`);
    });

    document.getElementById('free-limit').classList.add('d-none');
    document.getElementById('free-offer').classList.add('d-none');
    document.getElementById('refferal-toggle').classList.add('d-none');
    document.getElementById('refferal-offer').classList.add('d-none');
    document.getElementById('refferal-users').classList.add('d-none');
    document.getElementById('seasonal-expiredate').classList.add('d-none');
    document.getElementById('seasonal-offer').classList.add('d-none');
    document.getElementById('coupon-code').value = '';

})


// function clickToCreateCoupon(bid) {
//     var couponData = {};
//     var type = document.getElementById('coupon-type');
//     var subType = document.getElementById('coupon-subtype');
//     var limit = document.getElementById('coupon-user-limit');
//     var offerAmount = document.getElementById('coupon-offer-amount');
//     var expireDate = document.getElementById('coupon-seasonal-expiredate');
//     var offerPercentage = document.getElementById('coupon-offer-percentage');
//     var couponCode = document.getElementById('coupon-code');

//     resetErrors();

//     if (!isValid(type, 'type')) return;
//     couponData.type = type.value;
//     if (!isValid(subType, 'subtype')) return;
//     couponData.subType = subType.value;
//     if (subType.value === 'FREE') {
//         if (!isValid(limit, 'limit')) return;
//         if (!isValid(offerAmount, 'offer-amount')) return;
//         couponData.limit = limit.value;
//         couponData.discountAmount = offerAmount.value;
//     } else {
//         if (!isValid(expireDate, 'expiredate')) return;
//         if (!isValid(offerPercentage, 'offer-percentage')) return;
//         couponData.expiryDate = firebase.firestore.Timestamp.fromDate(new Date(expireDate.value));
//         couponData.discountPercentage = offerPercentage.value;
//     }
//     if (!isValid(couponCode, 'couponcode')) return;
//     couponData.code = couponCode.value;

//     console.log(couponData);

//     firebase.firestore().collection('Coupons').add({
//         date: firebase.firestore.Timestamp.fromDate(new Date()),
//         ...data
//     }).then(() => {
//         swal("Woooo...", "Coupon created successfully...", 'success').then(() => {
//             type.value = '';
//             subType.value = '';
//             couponCode.value = '';
//             limit.value = '';
//             offerAmount.value = '';
//             expireDate.value = '';
//             offerPercentage.value = '';
//             document.getElementById('seasonal-expiredate').classList.add('d-none');
//             document.getElementById('seasonal-offer').classList.add('d-none');
//             document.getElementById('free-limit').classList.add('d-none');
//             document.getElementById('free-offer').classList.add('d-none');
//         })
//     }).catch((error) => {
//         swal("Oops...", "Something went wrong...", 'error').then(() => {
//             console.error("ERROR: " + error.message);
//         })
//     })
// }

// function createCoupon(data) {
//     firebase.firestore().collection('Coupons').add({
//         date: firebase.firestore.Timestamp.fromDate(new Date()),
//         ...data
//     }).then(() => {
//         return true;
//     }).catch((err) => {
//         return false;
//     })
// }

// function isValid(inputElement, errorName) {
//     if (inputElement.value === '') {
//         document.querySelector(`.error-${errorName}`).classList.remove('d-none');
//         return false;
//     }
//     return true;
// }

// function resetErrors() {
//     const errors = [
//         'error-type',
//         'error-subtype',
//         'error-expiredate',
//         'error-offer-percentage',
//         'error-limit',
//         'error-offer-amount',
//         'error-couponcode',
//     ];
//     errors.forEach((err) => {
//         document.querySelector(`.${err}`).classList.add('d-none');
//     });
// }


async function clickToCreateCoupon(bid) {
    var couponData = {};
    var type = document.getElementById('coupon-type');
    var subType = document.getElementById('coupon-subtype');
    var limit = document.getElementById('coupon-user-limit');
    var offerAmount = document.getElementById('coupon-offer-amount');
    var expireDate = document.getElementById('coupon-seasonal-expiredate');
    var offerPercentage = document.getElementById('coupon-offer-percentage');
    var RefUsers = document.getElementById('coupon-ref-uses');
    var refToggle = document.getElementById('coupon-refferal-toggle');
    var refofferPercentage = document.getElementById('refferal-offer-percentage');
    var couponCode = document.getElementById('coupon-code');

    resetErrors();

    if (!isValid(type, 'type')) return;
    couponData.type = type.value;
    if (!isValid(subType, 'subtype')) return;
    couponData.subType = subType.value;
    if (subType.value === 'FREE') {
        if (!isValid(limit, 'limit')) return;
        if (!isValid(offerAmount, 'offer-amount')) return;
        couponData.limit = limit.value;
        couponData.discountAmount = offerAmount.value;
    } else if (subType.value === 'referral') {
        if (!isValid(RefUsers, 'ref-users')) return;
        if (!isValid(refofferPercentage, 'refferal-offer-percentage')) return;
        couponData.flag = refToggle.checked;
        couponData.agentDocId = $("#coupon-ref-uses").find('option:selected').data('id');
        // couponData.code = selected.data('code');
        couponData.discountPercentage = refofferPercentage.value;
    } else {
        if (!isValid(expireDate, 'expiredate')) return;
        if (!isValid(offerPercentage, 'offer-percentage')) return;
        couponData.expiryDate = firebase.firestore.Timestamp.fromDate(new Date(expireDate.value));
        couponData.discountPercentage = offerPercentage.value;
    }
    if (!isValid(couponCode, 'couponcode')) return;
    couponData.code = couponCode.value;

    console.log(couponData);

    try {
        document.getElementById(bid).innerHTML = '<i class="fas fa-spinner fa-spin"></i>';
        const success = await createCoupon(couponData);
        if (success) {
            document.getElementById(bid).innerHTML = 'Create Coupon';
            document.getElementById('createCoupon').disabled = true;
            $('#coupon-subtype').empty();
            $('#coupon-subtype').append('<option value="" selected disabled>Select Sub Type</option>' );
            document.getElementById('coupon-subtype').disabled = true;
            $(".error-ref-code").addClass("d-none");
            swal("Woooo...", "Coupon created successfully...", 'success').then(() => {
                resetFormFields();
            });
        } else {
            document.getElementById(bid).innerHTML = 'Create Coupon';
            swal("Oops...", "Something went wrong...", 'error').then(() => {
                console.error("ERROR: Failed to create coupon");
            });
        }
    } catch (error) {
        swal("Oops...", "Something went wrong...", 'error').then(() => {
            console.error("ERROR: " + error.message);
        });
    }
}


async function clickToCheckCode() {
    var code = $("#coupon-code").val().trim();
    console.log(code);

    // Clear previous errors
    $(".error-ref-code").addClass("d-none");

    if (code === '') {
        $(".error-ref-code").removeClass("d-none").html(`<span class="text-danger"><i class="fa-solid fa-circle-xmark mx-2"></i> Yoooo.. Please make sure to Enter any code like as " HK2018 " </span>`);
        return;
    }

    try {
        const fromShopAgents = await firebase.firestore().collection('ShopsAgents').where('code', '==', code).get();
        const fromCoupons = await firebase.firestore().collection('Coupons').where('code', '==', code).get();

        const codeExists = !fromShopAgents.empty || !fromCoupons.empty;

        if (codeExists) {

            if ($("#coupon-subtype").val() === 'referral') {
                document.getElementById('createCoupon').disabled = false;
                $(".error-ref-code").removeClass("d-none").html(`<span class="text-success"><i class="fa-solid fa-check-double mx-2"></i> Yeah.. You can go with this code. "${code}" Because your refered by ${$("#coupon-ref-uses").val()}.</span>`);
                return;
            }

            $(".error-ref-code").removeClass("d-none").html(`<span class="text-danger"><i class="fa-solid fa-circle-xmark mx-2"></i> Nooo.. The code "${code}" is already in use. Please choose a different code.</span>`);
            $("#coupon-code").val('');
        } else {
            // Show success message
            $(".error-ref-code").removeClass("d-none").html(`<span class="text-success"><i class="fa-solid fa-check-double mx-2"></i> Yeah.. You can go with this code. "${code}" is available.</span>`);
            document.getElementById('createCoupon').disabled = false;
        }


        console.log(`ShopsAgents size: ${fromShopAgents.size}`);
        console.log(`Coupons size: ${fromCoupons.size}`);

    } catch (error) {
        console.error("Error checking code: ", error);
    }
}


async function createCoupon(data) {
    try {
        await firebase.firestore().collection('Coupons').add({
            date: firebase.firestore.Timestamp.fromDate(new Date()),
            ...data
        });
        return true;
    } catch (err) {
        console.error("ERROR: " + err.message);
        return false;
    }
}

function isValid(inputElement, errorClassSuffix) {
    if (inputElement.value === '') {
        document.querySelector(`.error-${errorClassSuffix}`).classList.remove('d-none');
        return false;
    }
    return true;
}

function resetErrors() {
    const errors = [
        'error-type',
        'error-subtype',
        'error-expiredate',
        'error-offer-percentage',
        'error-limit',
        'error-offer-amount',
        'error-offer-amount',
        'error-ref-users',
        'error-refferal-offer-percentage',
    ];
    errors.forEach((err) => {
        document.querySelector(`.${err}`).classList.add('d-none');
    });
}

function resetFormFields() {
    var type = document.getElementById('coupon-type');
    var subType = document.getElementById('coupon-subtype');
    var limit = document.getElementById('coupon-user-limit');
    var offerAmount = document.getElementById('coupon-offer-amount');
    var expireDate = document.getElementById('coupon-seasonal-expiredate');
    var offerPercentage = document.getElementById('coupon-offer-percentage');
    var couponCode = document.getElementById('coupon-code');
    var RefUsers = document.getElementById('coupon-ref-uses');
    var refToggle = document.getElementById('coupon-refferal-toggle');
    var refofferPercentage = document.getElementById('refferal-offer-percentage');

    type.value = '';
    subType.value = '';
    couponCode.value = '';
    limit.value = '';
    offerAmount.value = '';
    expireDate.value = '';
    offerPercentage.value = '';
    refofferPercentage.value = '';
    RefUsers.value = '';
    refToggle.checked = false;
    document.getElementById('refferal-toggle').classList.add('d-none');
    document.getElementById('refferal-offer').classList.add('d-none');
    document.getElementById('refferal-users').classList.add('d-none');
    document.getElementById('seasonal-expiredate').classList.add('d-none');
    document.getElementById('seasonal-offer').classList.add('d-none');
    document.getElementById('free-limit').classList.add('d-none');
    document.getElementById('free-offer').classList.add('d-none');
}


function resetOnlyToggleThings() {
    
    var limit = document.getElementById('coupon-user-limit');
    var offerAmount = document.getElementById('coupon-offer-amount');
    var expireDate = document.getElementById('coupon-seasonal-expiredate');
    var offerPercentage = document.getElementById('coupon-offer-percentage');
    var couponCode = document.getElementById('coupon-code');
    var RefUsers = document.getElementById('coupon-ref-uses');
    var refToggle = document.getElementById('coupon-refferal-toggle');
    var refofferPercentage = document.getElementById('refferal-offer-percentage');
 
    couponCode.value = '';
    limit.value = '';
    offerAmount.value = '';
    expireDate.value = '';
    offerPercentage.value = '';
    refofferPercentage.value = '';
    RefUsers.value = '';
    refToggle.checked = false;
    document.getElementById('refferal-toggle').classList.add('d-none');
    document.getElementById('refferal-offer').classList.add('d-none');
    document.getElementById('refferal-users').classList.add('d-none');
    document.getElementById('seasonal-expiredate').classList.add('d-none');
    document.getElementById('seasonal-offer').classList.add('d-none');
    document.getElementById('free-limit').classList.add('d-none');
    document.getElementById('free-offer').classList.add('d-none');
}